package com.seoulentertainment.app.network

import android.util.Log
import android.webkit.CookieManager
import androidx.annotation.AnyThread
import com.seoulentertainment.app.app
import com.seoulentertainment.app.mvvm.debugWarning
import com.seoulentertainment.app.mvvm.safe
import com.lagradost.nicehttp.Requests.Companion.await
import com.lagradost.nicehttp.cookies
import kotlinx.coroutines.runBlocking
import okhttp3.Headers
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.net.URI


@AnyThread
class CloudflareKiller : Interceptor {
    companion object {
        const val TAG = "CloudflareKiller"
        private val ERROR_CODES = listOf(403, 503)
        private val CLOUDFLARE_SERVERS = listOf("cloudflare-nginx", "cloudflare")
        fun parseCookieMap(cookie: String): Map<String, String> {
            return cookie.split(";").associate {
                val split = it.split("=")
                (split.getOrNull(0)?.trim() ?: "") to (split.getOrNull(1)?.trim() ?: "")
            }.filter { it.key.isNotBlank() && it.value.isNotBlank() }
        }

        fun clearAllCookiesForUrl(url: String) {
            safe {
                val cookieManager = CookieManager.getInstance()
                val cookieStr = cookieManager.getCookie(url)
                if (!cookieStr.isNullOrBlank()) {
                    val cookies = parseCookieMap(cookieStr)
                    for (name in cookies.keys) {
                        cookieManager.setCookie(url, "$name=; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT")
                    }
                    cookieManager.flush()
                }
            }
        }
    }

    init {
        // Needs to clear cookies between sessions to generate new cookies.
        safe {
            // This can throw an exception on unsupported devices :(
            CookieManager.getInstance().removeAllCookies(null)
        }
    }

    val savedCookies: MutableMap<String, Map<String, String>> = mutableMapOf()

    /**
     * Gets the headers with cookies, webview user agent included!
     * */
    fun getCookieHeaders(url: String): Headers {
        val userAgentHeaders = WebViewResolver.webViewUserAgent?.let {
            mapOf("user-agent" to it)
        } ?: emptyMap()

        return getHeaders(userAgentHeaders, savedCookies[URI(url).host] ?: emptyMap())
    }

    override fun intercept(chain: Interceptor.Chain): Response = runBlocking {
        val request = chain.request()

        val hostCookies = savedCookies[request.url.host]
        if (hostCookies != null) {
            val response = proceed(request, hostCookies)
            if (!(response.header("Server") in CLOUDFLARE_SERVERS && response.code in ERROR_CODES)) {
                return@runBlocking response
            }
            Log.d(TAG, "Saved cookies failed with code ${response.code} for ${request.url}. Clearing and retrying...")
            response.close()
            savedCookies.remove(request.url.host)
            clearAllCookiesForUrl(request.url.toString())
        }

        val isEmbed69 = request.url.host.contains("embed69", ignoreCase = true)
        val cleanRequest = if (isEmbed69) {
            val builder = request.newBuilder()
                .removeHeader("X-Requested-With")
                .removeHeader("x-requested-with")
            val secHeaders = request.headers.names().filter { it.startsWith("sec-ch-ua", ignoreCase = true) }
            for (name in secHeaders) {
                builder.removeHeader(name)
            }
            builder.build()
        } else {
            request
        }

        val response = chain.proceed(cleanRequest)
        if (!(response.header("Server") in CLOUDFLARE_SERVERS && response.code in ERROR_CODES)) {
            return@runBlocking response
        } else {
            response.close()
            bypassCloudflare(cleanRequest)?.let {
                Log.d(TAG, "Succeeded bypassing cloudflare: ${request.url}")
                return@runBlocking it
            }
        }

        debugWarning({ true }) { "Failed cloudflare at: ${request.url}" }
        return@runBlocking chain.proceed(cleanRequest)
    }

    private fun getWebViewCookie(url: String): String? {
        return safe {
            CookieManager.getInstance()?.getCookie(url)
        }
    }

    private fun trySolveWithSavedCookies(request: Request, oldClearance: String? = null): Boolean {
        // Not sure if this takes expiration into account
        return getWebViewCookie(request.url.toString())?.let { cookie ->
            val cookieMap = parseCookieMap(cookie)
            val newClearance = cookieMap["cf_clearance"]
            val solved = !newClearance.isNullOrBlank() && newClearance != oldClearance
            if (solved) savedCookies[request.url.host] = cookieMap
            solved
        } ?: false
    }

    private fun getCleanMobileUserAgent(): String? {
        val defaultUa = WebViewResolver.getWebViewUserAgent() ?: return null
        return defaultUa.replace("; wv", "").replace(Regex("Version/\\d+\\.\\d+\\s"), "")
    }

    private suspend fun proceed(request: Request, cookies: Map<String, String>): Response {
        val isEmbed69 = request.url.host.contains("embed69", ignoreCase = true)
        val targetUa = WebViewResolver.getWebViewUserAgent()
        val userAgentMap = targetUa?.let {
            mapOf("user-agent" to it)
        } ?: emptyMap()

        val cleanHeaders = (request.headers.toMap() + userAgentMap).toMutableMap()
        if (isEmbed69) {
            cleanHeaders.remove("X-Requested-With")
            cleanHeaders.remove("x-requested-with")
            val secKeys = cleanHeaders.keys.filter { it.startsWith("sec-ch-ua", ignoreCase = true) }
            for (key in secKeys) {
                cleanHeaders.remove(key)
            }
        }

        val headers =
            getHeaders(cleanHeaders, cookies + request.cookies)
        return app.baseClient.newCall(
            request.newBuilder()
                .headers(headers)
                .build()
        ).await()
    }

    private suspend fun bypassCloudflare(request: Request): Response? {
        val url = request.url.toString()
        val isEmbed69 = request.url.host.contains("embed69", ignoreCase = true)

        val oldCookie = getWebViewCookie(url) ?: ""
        val oldClearance = parseCookieMap(oldCookie)["cf_clearance"]

        savedCookies.remove(request.url.host)
        clearAllCookiesForUrl(url)

        Log.d(TAG, "Loading webview to solve cloudflare for ${request.url}. Old clearance: $oldClearance")
        val targetUa = WebViewResolver.getWebViewUserAgent()
        WebViewResolver(
            // Never exit based on url
            Regex(".^"),
            // Cloudflare needs default user agent
            userAgent = targetUa,
            // Cannot use okhttp (i think intercepting cookies fails which causes the issues)
            useOkhttp = true,
            // Match every url for the requestCallBack
            additionalUrls = listOf(Regex("."))
        ).resolveUsingWebView(
            url
        ) {
            trySolveWithSavedCookies(request, oldClearance)
        }

        val cookies = savedCookies[request.url.host] ?: return null
        return proceed(request, cookies)
    }
}
