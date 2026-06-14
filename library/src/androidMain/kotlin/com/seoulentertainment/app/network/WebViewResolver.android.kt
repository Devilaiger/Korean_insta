package com.seoulentertainment.app.network

import android.annotation.SuppressLint
import android.content.Context
import android.net.http.SslError
import android.webkit.*
import com.lagradost.api.Log
import com.lagradost.api.getContext
import com.seoulentertainment.app.app
import com.seoulentertainment.app.mvvm.debugException
import com.seoulentertainment.app.mvvm.logError
import com.seoulentertainment.app.mvvm.safe
import com.seoulentertainment.app.utils.Coroutines.atomicListOf
import com.seoulentertainment.app.utils.Coroutines.main
import com.seoulentertainment.app.utils.Coroutines.mainWork
import com.seoulentertainment.app.utils.Coroutines.runOnMainThread
import com.lagradost.nicehttp.requestCreator
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import okhttp3.Headers.Companion.toHeaders
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.net.URI

/**
 * When used as Interceptor additionalUrls cannot be returned, use WebViewResolver(...).resolveUsingWebView(...)
 * @param interceptUrl will stop the WebView when reaching this url.
 * @param additionalUrls this will make resolveUsingWebView also return all other requests matching the list of Regex.
 * @param userAgent if null then will use the default user agent
 * @param useOkhttp will try to use the okhttp client as much as possible, but this might cause some requests to fail. Disable for cloudflare.
 * @param script pass custom js to execute
 * @param scriptCallback will be called with the result from custom js
 * @param timeout close webview after timeout
 * */
actual class WebViewResolver actual constructor(
    val interceptUrl: Regex,
    val additionalUrls: List<Regex>,
    val userAgent: String?,
    val useOkhttp: Boolean,
    val script: String?,
    val scriptCallback: ((String) -> Unit)?,
    val timeout: Long
) :
    Interceptor {

    actual companion object {
        actual var webViewUserAgent: String? = null
        actual val DEFAULT_TIMEOUT = 60_000L
        private const val TAG = "WebViewResolver"

        @JvmName("getWebViewUserAgent1")
        fun getWebViewUserAgent(): String? {
            return webViewUserAgent ?: (getContext() as? Context)?.let { ctx ->
                runBlocking {
                    mainWork {
                        WebView(ctx).settings.userAgentString.also { userAgent ->
                            webViewUserAgent = userAgent
                        }
                    }
                }
            }
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        return runBlocking {
            val fixedRequest = resolveUsingWebView(request).first
            return@runBlocking chain.proceed(fixedRequest ?: request)
        }
    }

    actual suspend fun resolveUsingWebView(
        url: String,
        referer: String?,
        method: String,
        requestCallBack: (Request) -> Boolean,
    ): Pair<Request?, List<Request>> =
        resolveUsingWebView(url, referer, emptyMap(), method, requestCallBack)

    actual suspend fun resolveUsingWebView(
        url: String,
        referer: String?,
        headers: Map<String, String>,
        method: String,
        requestCallBack: (Request) -> Boolean,
    ): Pair<Request?, List<Request>> {
        return try {
            resolveUsingWebView(
                requestCreator(method, url, referer = referer, headers = headers), requestCallBack
            )
        } catch (e: java.lang.IllegalArgumentException) {
            logError(e)
            debugException { "ILLEGAL URL IN resolveUsingWebView!" }
            return null to emptyList()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    actual suspend fun resolveUsingWebView(
        request: Request,
        requestCallBack: (Request) -> Boolean
    ): Pair<Request?, List<Request>> {
        val url = request.url.toString()
        val headers = request.headers
        Log.i(TAG, "Initial web-view request: $url")
        var webView: WebView? = null
        // Extra assurance it exits as it should.
        var shouldExit = false

        fun destroyWebView() {
            main {
                webView?.stopLoading()
                webView?.destroy()
                webView = null
                shouldExit = true
                Log.i(TAG, "Destroyed webview")
            }
        }

        var fixedRequest: Request? = null
        val extraRequestList = atomicListOf<Request>()



        main {
            try {
                webView = WebView(
                    (getContext() as? Context)
                        ?: throw RuntimeException("No base context in WebViewResolver")
                ).apply {
                    // Bare minimum to bypass captcha
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true

                    try {
                        val cookieManager = android.webkit.CookieManager.getInstance()
                        cookieManager.setAcceptThirdPartyCookies(this, true)
                    } catch (e: Throwable) {
                        android.util.Log.e(TAG, "Failed to enable third party cookies", e)
                    }

                    webViewUserAgent = settings.userAgentString
                    // Don't set user agent, setting user agent will make cloudflare break.
                    if (userAgent != null) {
                        settings.userAgentString = userAgent
                    }
                    // Blocks unnecessary images, remove if captcha fucks.
//                    settings.blockNetworkImage = true
                }

                webView?.webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView,
                        request: WebResourceRequest
                    ): WebResourceResponse? = runBlocking {
                        val webViewUrl = request.url.toString()
                        Log.i(TAG, "Loading WebView URL: $webViewUrl")

                        if (script != null) {
                            runOnMainThread {
                                view.evaluateJavascript(script)
                                { scriptCallback?.invoke(it) }
                            }
                        }

                        if (interceptUrl.containsMatchIn(webViewUrl)) {
                            fixedRequest = request.toRequest()?.also {
                                requestCallBack(it)
                            }
                            Log.i(TAG, "Web-view request finished: $webViewUrl")
                            destroyWebView()
                            return@runBlocking null
                        }

                        if (additionalUrls.any { it.containsMatchIn(webViewUrl) }) {
                            request.toRequest()?.also {
                                if (requestCallBack(it)) destroyWebView()
                            }?.let(extraRequestList::add)
                        }

                        // Suppress image requests as we don't display them anywhere
                        // Less data, low chance of causing issues.
                        // blockNetworkImage also does this job but i will keep it for the future.
                        val blacklistedFiles = listOf(
                            ".jpg",
                            ".png",
                            ".webp",
                            ".mpg",
                            ".mpeg",
                            ".jpeg",
                            ".webm",
                            ".mp4",
                            ".mp3",
                            ".gifv",
                            ".flv",
                            ".asf",
                            ".mov",
                            ".mng",
                            ".mkv",
                            ".ogg",
                            ".avi",
                            ".wav",
                            ".woff2",
                            ".woff",
                            ".ttf",
                            ".css",
                            ".vtt",
                            ".srt",
                            ".ts",
                            ".gif",
                            // Warning, this might fuck some future sites, but it's used to make Sflix work.
                            "wss://"
                        )

                        /** NOTE!  request.requestHeaders is not perfect!
                         *  They don't contain all the headers the browser actually gives.
                         *  Overriding with okhttp might fuck up otherwise working requests,
                         *  e.g the recaptcha request.
                         * */
                        return@runBlocking try {
                            when {
                                blacklistedFiles.any { URI(webViewUrl).path.contains(it) } || webViewUrl.endsWith(
                                    "/favicon.ico"
                                ) -> WebResourceResponse(
                                    "image/png",
                                    null,
                                    null
                                )

                                (webViewUrl.contains("recaptcha") || webViewUrl.contains("/cdn-cgi/")) && (!webViewUrl.contains("embed69", ignoreCase = true) || request.method == "POST") -> super.shouldInterceptRequest(
                                    view,
                                    request
                                )

                                useOkhttp && request.method == "GET" -> {
                                    val isEmbed69 = webViewUrl.contains("embed69", ignoreCase = true)
                                    val cleanHeaders = request.requestHeaders.toMutableMap()
                                    if (isEmbed69) {
                                        cleanHeaders.remove("X-Requested-With")
                                        cleanHeaders.remove("x-requested-with")
                                        cleanHeaders["X-From-WebView"] = "true"
                                        if (userAgent != null) {
                                            cleanHeaders.remove("User-Agent")
                                            cleanHeaders.remove("user-agent")
                                            cleanHeaders["User-Agent"] = userAgent
                                        }
                                        val secKeys = cleanHeaders.keys.filter { it.startsWith("sec-ch-ua", ignoreCase = true) }
                                        for (key in secKeys) {
                                            cleanHeaders.remove(key)
                                        }
                                        val webViewCookies = try {
                                            CookieManager.getInstance().getCookie(webViewUrl)
                                        } catch (e: Exception) {
                                            null
                                        }
                                        if (!webViewCookies.isNullOrBlank()) {
                                            cleanHeaders.remove("Cookie")
                                            cleanHeaders.remove("cookie")
                                            cleanHeaders["Cookie"] = webViewCookies
                                        }
                                    }
                                    
                                    val okhttpRequest = okhttp3.Request.Builder()
                                        .url(webViewUrl)
                                        .headers(cleanHeaders.toHeaders())
                                        .get()
                                        .build()
                                    val okhttpResponse = app.baseClient.newCall(okhttpRequest).execute()
                                    
                                    if (isEmbed69) {
                                        val cookies = okhttpResponse.headers("Set-Cookie")
                                        for (cookie in cookies) {
                                            CookieManager.getInstance().setCookie(webViewUrl, cookie)
                                        }
                                        CookieManager.getInstance().flush()
                                    }
                                    
                                    okhttpResponse.toWebResourceResponse()
                                }

                                useOkhttp && request.method == "POST" -> {
                                    val isEmbed69 = webViewUrl.contains("embed69", ignoreCase = true)
                                    val cleanHeaders = request.requestHeaders.toMutableMap()
                                    if (isEmbed69) {
                                        cleanHeaders.remove("X-Requested-With")
                                        cleanHeaders.remove("x-requested-with")
                                        cleanHeaders["X-From-WebView"] = "true"
                                        if (userAgent != null) {
                                            cleanHeaders.remove("User-Agent")
                                            cleanHeaders.remove("user-agent")
                                            cleanHeaders["User-Agent"] = userAgent
                                        }
                                        val secKeys = cleanHeaders.keys.filter { it.startsWith("sec-ch-ua", ignoreCase = true) }
                                        for (key in secKeys) {
                                            cleanHeaders.remove(key)
                                        }
                                        val webViewCookies = try {
                                            CookieManager.getInstance().getCookie(webViewUrl)
                                        } catch (e: Exception) {
                                            null
                                        }
                                        if (!webViewCookies.isNullOrBlank()) {
                                            cleanHeaders.remove("Cookie")
                                            cleanHeaders.remove("cookie")
                                            cleanHeaders["Cookie"] = webViewCookies
                                        }
                                    }
                                    
                                    val okhttpRequest = okhttp3.Request.Builder()
                                        .url(webViewUrl)
                                        .headers(cleanHeaders.toHeaders())
                                        .post("".toRequestBody())
                                        .build()
                                    val okhttpResponse = app.baseClient.newCall(okhttpRequest).execute()
                                    
                                    if (isEmbed69) {
                                        val cookies = okhttpResponse.headers("Set-Cookie")
                                        for (cookie in cookies) {
                                            CookieManager.getInstance().setCookie(webViewUrl, cookie)
                                        }
                                        CookieManager.getInstance().flush()
                                    }
                                    
                                    okhttpResponse.toWebResourceResponse()
                                }

                                else -> super.shouldInterceptRequest(
                                    view,
                                    request
                                )
                            }
                        } catch (_: Exception) {
                            null
                        }
                    }

                    @SuppressLint("WebViewClientOnReceivedSslError")
                    override fun onReceivedSslError(
                        view: WebView?,
                        handler: SslErrorHandler?,
                        error: SslError?
                    ) {
                        handler?.proceed() // Ignore ssl issues
                    }

                    override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                        Log.i(TAG, "onPageStarted: $url")
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        Log.i(TAG, "onPageFinished: $url")
                        view?.evaluateJavascript("document.title") { title ->
                            Log.i(TAG, "Page Title: $title")
                        }
                        view?.evaluateJavascript("document.documentElement.outerHTML") { html ->
                            Log.i(TAG, "Page HTML: $html")
                        }
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        errorCode: Int,
                        description: String?,
                        failingUrl: String?
                    ) {
                        Log.e(TAG, "onReceivedError: code=$errorCode, desc=$description, url=$failingUrl")
                    }

                    override fun onReceivedHttpError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        errorResponse: WebResourceResponse?
                    ) {
                        Log.e(TAG, "onReceivedHttpError: url=${request?.url}, code=${errorResponse?.statusCode}, msg=${errorResponse?.reasonPhrase}")
                    }
                }
                webView?.webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                        android.util.Log.i("WebViewConsole", "${consoleMessage?.messageLevel()}: ${consoleMessage?.message()}")
                        return true
                    }
                }
                val customHeaders = headers.toMap().toMutableMap()
                if (url.contains("embed69", ignoreCase = true)) {
                    customHeaders["X-Requested-With"] = "com.android.chrome"
                }
                webView?.loadUrl(url, customHeaders)
            } catch (e: Exception) {
                logError(e)
            }
        }

        var loop = 0
        // Timeouts after this amount, 60s
        val totalTime = timeout

        val delayTime = 100L

        // A bit sloppy, but couldn't find a better way
        while (loop < totalTime / delayTime && !shouldExit) {
            if (fixedRequest != null) return fixedRequest to extraRequestList
            delay(delayTime)
            loop += 1
        }

        Log.i(TAG, "Web-view timeout after ${totalTime / 1000}s")
        destroyWebView()
        return fixedRequest to extraRequestList
    }
}

fun WebResourceRequest.toRequest(): Request? {
    val webViewUrl = this.url.toString()

    // If invalid url then it can crash with
    // java.lang.IllegalArgumentException: Expected URL scheme 'http' or 'https' but was 'data'
    // At Request.Builder().url(addParamsToUrl(url, params))
    return safe {
        requestCreator(
            this.method,
            webViewUrl,
            this.requestHeaders,
        )
    }
}

fun Response.toWebResourceResponse(): WebResourceResponse {
    val contentTypeValue = this.header("Content-Type")
    // 1. contentType. 2. charset
    val typeRegex = Regex("""(.*);(?:.*charset=(.*)(?:|;)|)""")
    val contentType = if (contentTypeValue != null) {
        val found = typeRegex.find(contentTypeValue)
        found?.groupValues?.getOrNull(1)?.ifBlank { null } ?: contentTypeValue
    } else {
        "application/octet-stream"
    }
    val charset = if (contentTypeValue != null) {
        val found = typeRegex.find(contentTypeValue)
        found?.groupValues?.getOrNull(2)?.ifBlank { null }
    } else {
        null
    }

    return WebResourceResponse(
        contentType,
        charset,
        this.code,
        this.message.ifBlank { "OK" },
        this.headers.toMap(),
        this.body.byteStream()
    )
}
