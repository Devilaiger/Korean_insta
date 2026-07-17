package com.seoulentertainment.app.network

import android.content.Context
import androidx.preference.PreferenceManager
import com.seoulentertainment.app.Prerelease
import com.seoulentertainment.app.R
import com.seoulentertainment.app.USER_AGENT
import com.seoulentertainment.app.mvvm.safe
import com.lagradost.nicehttp.Requests
import com.lagradost.nicehttp.ignoreAllSSLErrors
import okhttp3.Cache
import okhttp3.Headers
import okhttp3.Headers.Companion.toHeaders
import okhttp3.OkHttpClient
import org.conscrypt.Conscrypt
import java.io.File
import java.security.Security
import okhttp3.ResponseBody.Companion.toResponseBody
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.delay

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import okhttp3.HttpUrl.Companion.toHttpUrl

// Backwards compatible constructor, mark as deprecated later
fun Requests.initClient(context: Context) {
    this.baseClient = buildDefaultClient(context)
}

/** Only use ignoreSSL if you know what you are doing*/
@Prerelease
fun Requests.initClient(context: Context, ignoreSSL: Boolean = false) {
    this.baseClient = buildDefaultClient(context, ignoreSSL)
}


object IPv4OnlyDns : okhttp3.Dns {
    override fun lookup(hostname: String): List<java.net.InetAddress> {
        val addresses = okhttp3.Dns.SYSTEM.lookup(hostname)
        val ipv4 = addresses.filter { it is java.net.Inet4Address }
        return if (ipv4.isNotEmpty()) ipv4 else addresses
    }
}

class DnsFallbackInterceptor(private val clientProvider: () -> OkHttpClient) : Interceptor {
    companion object {
        private val dohHosts = ConcurrentHashMap<String, Boolean>()
    }

    private val dohClient: OkHttpClient by lazy {
        val base = clientProvider()
        val bootstrapClient = base.newBuilder()
            .apply {
                interceptors().removeAll { it is DnsFallbackInterceptor }
                interceptors().removeAll { it is Http11ForcedInterceptor }
                dns(IPv4OnlyDns)
            }
            .build()

        val dnsOverHttps = okhttp3.dnsoverhttps.DnsOverHttps.Builder()
            .client(bootstrapClient)
            .url("https://cloudflare-dns.com/dns-query".toHttpUrl())
            .bootstrapDnsHosts(
                listOf(
                    "1.1.1.1",
                    "1.0.0.1"
                ).map { java.net.InetAddress.getByName(it) }
            )
            .build()

        val filteredDns = object : okhttp3.Dns {
            override fun lookup(hostname: String): List<java.net.InetAddress> {
                val addresses = dnsOverHttps.lookup(hostname)
                val ipv4 = addresses.filter { it is java.net.Inet4Address }
                return if (ipv4.isNotEmpty()) ipv4 else addresses
            }
        }

        bootstrapClient.newBuilder()
            .dns(filteredDns)
            .build()
    }

    private val dohHttp11Client: OkHttpClient by lazy {
        dohClient.newBuilder()
            .protocols(listOf(okhttp3.Protocol.HTTP_1_1))
            .build()
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val host = request.url.host
        val isForcedHttp11Host = host.contains("rezka", ignoreCase = true) || host.contains("megakino", ignoreCase = true)
        val activeClient = if (isForcedHttp11Host) dohHttp11Client else dohClient

        if (dohHosts.containsKey(host)) {
            return try {
                activeClient.newCall(request).execute()
            } catch (e: IOException) {
                throw e
            }
        }

        try {
            return chain.proceed(request)
        } catch (e: IOException) {
            android.util.Log.d("DnsFallback", "Request failed for $host: ${e.message}. Retrying with Cloudflare DoH...")
            try {
                val response = activeClient.newCall(request).execute()
                if (response.isSuccessful || response.code < 500) {
                    dohHosts[host] = true
                    android.util.Log.d("DnsFallback", "DoH retry succeeded for $host. Marked for subsequent requests.")
                    return response
                }
                return response
            } catch (dohEx: IOException) {
                android.util.Log.e("DnsFallback", "DoH retry also failed for $host", dohEx)
                throw e
            }
        }
    }
}

class Http11ForcedInterceptor(private val clientProvider: () -> OkHttpClient) : Interceptor {
    private val http11Client: OkHttpClient by lazy {
        val base = clientProvider()
        base.newBuilder()
            .apply {
                interceptors().removeAll { it is Http11ForcedInterceptor }
            }
            .protocols(listOf(okhttp3.Protocol.HTTP_1_1))
            .build()
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val host = request.url.host
        if (host.contains("rezka", ignoreCase = true) || host.contains("megakino", ignoreCase = true)) {
            android.util.Log.d("RequestsHelper", "Forcing HTTP/1.1 for $host")
            return http11Client.newCall(request).execute()
        }
        return chain.proceed(request)
    }
}

class Embed69CloudflareInterceptor(private val cloudflareKiller: CloudflareKiller) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header("X-From-WebView") == "true") {
            val cleanRequest = request.newBuilder()
                .removeHeader("X-From-WebView")
                .build()
            return chain.proceed(cleanRequest)
        }
        val host = request.url.host
        if (host.contains("embed69", ignoreCase = true)) {
            val cookie = request.header("Cookie")
            if (cookie != null && cookie.contains("cf_clearance")) {
                return chain.proceed(request)
            }
            android.util.Log.d("Embed69CF", "Routing through CloudflareKiller for host: $host")
            return cloudflareKiller.intercept(chain)
        }
        return chain.proceed(request)
    }
}

class Embed69CookieSyncInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url
        val host = url.host
        val response = chain.proceed(request)
        if (host.contains("embed69", ignoreCase = true)) {
            val setCookies = response.headers("Set-Cookie")
            if (setCookies.isNotEmpty()) {
                val urlString = url.toString()
                for (cookie in setCookies) {
                    try {
                        android.webkit.CookieManager.getInstance().setCookie(urlString, cookie)
                    } catch (e: Exception) {
                        // ignore
                    }
                }
                try {
                    android.webkit.CookieManager.getInstance().flush()
                } catch (e: Exception) {
                    // ignore
                }
            }
        }
        return response
    }
}

class WebViewCookieJar : okhttp3.CookieJar {
    override fun saveFromResponse(url: okhttp3.HttpUrl, cookies: List<okhttp3.Cookie>) {
        val host = url.host
        if (!(host.contains("embed69", ignoreCase = true) || host.contains("rezka", ignoreCase = true) || host.contains("hdrezka", ignoreCase = true))) return
        val urlString = url.toString()
        val cookieManager = android.webkit.CookieManager.getInstance()
        for (cookie in cookies) {
            try {
                cookieManager.setCookie(urlString, cookie.toString())
            } catch (e: Exception) {}
        }
        try {
            cookieManager.flush()
        } catch (e: Exception) {}
    }

    override fun loadForRequest(url: okhttp3.HttpUrl): List<okhttp3.Cookie> {
        val host = url.host
        if (!(host.contains("embed69", ignoreCase = true) || host.contains("rezka", ignoreCase = true) || host.contains("hdrezka", ignoreCase = true))) return emptyList()
        val urlString = url.toString()
        val cookieManager = android.webkit.CookieManager.getInstance()
        val cookieString = try {
            cookieManager.getCookie(urlString)
        } catch (e: Exception) {
            null
        }
        if (cookieString.isNullOrBlank()) return emptyList()
        return cookieString.split(";").mapNotNull {
            try {
                okhttp3.Cookie.parse(url, it.trim())
            } catch (e: Exception) {
                null
            }
        }
    }
}

class MirrorRedirectInterceptor : Interceptor {
    private fun isRealHDrezkaResponse(bodyString: String): Boolean {
        return bodyString.contains("b-content") || bodyString.contains("b-post") || bodyString.contains("b-container")
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val originalUrl = request.url
        val host = originalUrl.host

        if (host.equals("rezka.ag", ignoreCase = true) || host.endsWith(".rezka.ag", ignoreCase = true)) {
            try {
                val response = chain.proceed(request)
                if (response.isSuccessful) {
                    val contentType = response.body?.contentType()
                    if (contentType?.subtype == "html") {
                        val bodyBytes = response.body?.bytes()
                        if (bodyBytes != null) {
                            val bodyString = String(bodyBytes, Charsets.UTF_8)
                            if (isRealHDrezkaResponse(bodyString)) {
                                val newBody = bodyBytes.toResponseBody(contentType)
                                return response.newBuilder().body(newBody).build()
                            }
                        }
                    } else {
                        return response
                    }
                }
                response.close()
            } catch (e: Exception) {
                // Ignore and fallback
            }

            val newHost = if (host.equals("rezka.ag", ignoreCase = true)) {
                "hdrezka.me"
            } else {
                host.substringBefore("rezka.ag") + "hdrezka.me"
            }
            val newUrl = originalUrl.newBuilder()
                .host(newHost)
                .build()

            val newHeaders = request.headers.newBuilder()
            request.header("Referer")?.let { referer ->
                if (referer.contains("rezka.ag", ignoreCase = true)) {
                    newHeaders.set("Referer", referer.replace("rezka.ag", "hdrezka.me", ignoreCase = true))
                }
            }
            request.header("Origin")?.let { origin ->
                if (origin.contains("rezka.ag", ignoreCase = true)) {
                    newHeaders.set("Origin", origin.replace("rezka.ag", "hdrezka.me", ignoreCase = true))
                }
            }

            val newRequest = request.newBuilder()
                .url(newUrl)
                .headers(newHeaders.build())
                .build()

            android.util.Log.d("MirrorRedirect", "Redirecting request from $host to $newHost due to failure/block")
            return chain.proceed(newRequest)
        }

        return chain.proceed(request)
    }
}

class AnubisBypassInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val host = request.url.host
        if (!(host.contains("rezka", ignoreCase = true) || host.contains("hdrezka", ignoreCase = true))) {
            return chain.proceed(request)
        }

        val response = chain.proceed(request)
        if (response.code != 200) {
            return response
        }

        val contentType = response.body?.contentType()
        if (contentType?.subtype != "html") {
            return response
        }

        val bodyBytes = response.body?.bytes() ?: return response
        val bodyString = String(bodyBytes, Charsets.UTF_8)

        if (bodyString.contains("Проверяем, что вы не бот!") || bodyString.contains("anubis") || bodyString.contains("loading-process") || bodyString.contains("consentmanager")) {
            response.close()
            android.util.Log.d("AnubisBypass", "Anubis challenge/consent page detected on $host for url: ${request.url}. Solving with WebView...")

            runBlocking {
                val targetUa = com.seoulentertainment.app.network.WebViewResolver.getWebViewUserAgent()
                // Resolve using WebView with useOkhttp = false to execute JavaScript challenge
                com.seoulentertainment.app.network.WebViewResolver(
                    interceptUrl = Regex(".^"),
                    additionalUrls = listOf(Regex(".")),
                    userAgent = targetUa,
                    useOkhttp = false,
                    timeout = 10_000L
                ).resolveUsingWebView(request.url.toString()) {
                    false
                }
                // Wait for the JS challenge to execute and cookies to set
                delay(7000)
            }

            android.util.Log.d("AnubisBypass", "WebView solving completed. Retrying OkHttp request...")
            // Re-create the request so it picks up the new cookies from the CookieManager
            return chain.proceed(request.newBuilder().build())
        } else {
            // Not a challenge page. Recreate the response body so caller can read it
            val newBody = bodyBytes.toResponseBody(contentType)
            return response.newBuilder().body(newBody).build()
        }
    }
}

class DynamicDomainRedirectInterceptor(private val context: Context) : Interceptor {
    companion object {
        private const val DYNAMIC_DOMAINS_URL = "https://raw.githubusercontent.com/phisher98/TVVVV/refs/heads/main/domains.json"
        private val cachedDomains = ConcurrentHashMap<String, String>()
        private var lastFetchTime = 0L
        private val FETCH_COOLDOWN_MS = 10_000L
    }

    private val prefs by lazy {
        PreferenceManager.getDefaultSharedPreferences(context)
    }

    init {
        try {
            val keys = prefs.all.keys.filter { it.startsWith("dynamic_domain_") }
            for (prefKey in keys) {
                val domainKey = prefKey.substringAfter("dynamic_domain_")
                prefs.getString(prefKey, null)?.let { value ->
                    cachedDomains[domainKey] = value
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getDomainKeyForHost(host: String): String? {
        val lowerHost = host.lowercase()
        return when {
            lowerHost.contains("allmovieland") -> "allmovieland"
            lowerHost.contains("hubcloud") -> "hubcloud"
            lowerHost.contains("hdhub4u") || lowerHost.contains("hdstream4u") -> "HDHUB4u"
            lowerHost.contains("tamilultra") -> "tamilultra"
            lowerHost.contains("moviesmod") -> "moviesmod"
            lowerHost.contains("vegamovies") || lowerHost.contains("vcloud") -> "vegamovies"
            lowerHost.contains("uhdmovies") || lowerHost.contains("driveleech") -> "UHDMovies"
            lowerHost.contains("moviesdrive") -> "moviesdrive"
            lowerHost.contains("bollyflix") -> "bollyflix"
            lowerHost.contains("multimovies") -> "MultiMovies"
            lowerHost.contains("telugumv") -> "telugumv"
            lowerHost.contains("extramovies") -> "extramovies"
            lowerHost.contains("filmyfly") -> "filmyfly"
            lowerHost.contains("filmycab") -> "filmycab"
            lowerHost.contains("tellyhd") -> "tellyhd"
            lowerHost.contains("banglaplex") -> "banglaplex"
            lowerHost.contains("toonstream") -> "toonstream"
            lowerHost.contains("4khdhub") -> "4khdhub"
            lowerHost.contains("watch32") -> "watch32"
            lowerHost.contains("topmovies") -> "topMovies"
            lowerHost.contains("hdmovie2") -> "hdmovie2"
            lowerHost.contains("rogmovies") -> "rogmovies"
            lowerHost.contains("luxmovies") -> "luxmovies"
            lowerHost.contains("hindmoviez") || lowerHost.contains("gdshine") -> "hindmoviez"
            lowerHost.contains("tamilblasters") || lowerHost.contains("tryzendm") -> "tamilblasters"
            lowerHost.contains("katmoviehd") || lowerHost.contains("katdrama") -> "katmoviehd"
            else -> null
        }
    }


    private fun rewriteUrl(originalUrl: okhttp3.HttpUrl, targetDomain: String): okhttp3.HttpUrl {
        val cleanDomain = targetDomain.trim()
            .replace("https://", "")
            .replace("http://", "")
            .removeSuffix("/")
        return originalUrl.newBuilder()
            .host(cleanDomain)
            .build()
    }

    private fun rewriteRequest(request: Request, originalHost: String, targetDomain: String): Request {
        val newUrl = rewriteUrl(request.url, targetDomain)
        val newHost = newUrl.host
        val newHeaders = request.headers.newBuilder()
        request.header("Referer")?.let { referer ->
            if (referer.contains(originalHost, ignoreCase = true)) {
                newHeaders.set("Referer", referer.replace(originalHost, newHost, ignoreCase = true))
            }
        }
        request.header("Origin")?.let { origin ->
            if (origin.contains(originalHost, ignoreCase = true)) {
                newHeaders.set("Origin", origin.replace(originalHost, newHost, ignoreCase = true))
            }
        }
        return request.newBuilder()
            .url(newUrl)
            .headers(newHeaders.build())
            .build()
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val originalUrl = request.url
        val originalHost = originalUrl.host

        if (request.url.toString().contains(DYNAMIC_DOMAINS_URL)) {
            return chain.proceed(request)
        }

        val domainKey = getDomainKeyForHost(originalHost)
        val cachedDomain = domainKey?.let { cachedDomains[it] }

        var activeRequest = request
        if (cachedDomain != null) {
            activeRequest = rewriteRequest(request, originalHost, cachedDomain)
        }

        var response: Response? = null
        var exception: IOException? = null

        try {
            response = chain.proceed(activeRequest)
        } catch (e: IOException) {
            exception = e
        }

        val isFailure = exception != null || response == null || response.code == 404 || response.code in 502..504
        if (isFailure) {
            val didUpdate = fetchLatestDomains()
            if (didUpdate && domainKey != null) {
                val newDomain = cachedDomains[domainKey]
                if (newDomain != null && newDomain != cachedDomain) {
                    response?.close()
                    val retriedRequest = rewriteRequest(request, originalHost, newDomain)
                    try {
                        return chain.proceed(retriedRequest)
                    } catch (e: IOException) {
                        throw e
                    }
                }
            }
        }

        if (exception != null) {
            throw exception
        }
        return response!!
    }

    @Synchronized
    private fun fetchLatestDomains(): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastFetchTime < FETCH_COOLDOWN_MS) {
            return false
        }
        lastFetchTime = now

        try {
            val cleanClient = OkHttpClient.Builder()
                .connectTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
                .ignoreAllSSLErrors()
                .build()

            val req = Request.Builder()
                .url(DYNAMIC_DOMAINS_URL)
                .header("User-Agent", "Mozilla/5.0")
                .build()

            cleanClient.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val jsonStr = res.body?.string() ?: return false
                    val json = org.json.JSONObject(jsonStr)
                    var updated = false
                    val editor = prefs.edit()
                    for (key in json.keys()) {
                        val value = json.optString(key)
                        if (!value.isNullOrBlank()) {
                            val oldValue = cachedDomains[key]
                            if (oldValue != value) {
                                cachedDomains[key] = value
                                editor.putString("dynamic_domain_$key", value)
                                updated = true
                            }
                        }
                    }
                    editor.apply()
                    return updated
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }
}

// Backwards compatible constructor, mark as deprecated later
fun buildDefaultClient(context: Context): OkHttpClient {
    return buildDefaultClient(context, false)
}

/** Only use ignoreSSL if you know what you are doing*/
@Prerelease
fun buildDefaultClient(context: Context, ignoreSSL: Boolean = false): OkHttpClient {
    safe { Security.insertProviderAt(Conscrypt.newProvider(), 1) }
    
    lateinit var client: OkHttpClient
    val dynamicRedirectInterceptor = DynamicDomainRedirectInterceptor(context)
    val redirectInterceptor = MirrorRedirectInterceptor()
    val fallbackInterceptor = DnsFallbackInterceptor { client }
    val http11Interceptor = Http11ForcedInterceptor { client }
    val embed69Interceptor = Embed69CloudflareInterceptor(CloudflareKiller())

    client = OkHttpClient.Builder()
        .cookieJar(WebViewCookieJar())
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .apply {
            if (ignoreSSL) {
                ignoreAllSSLErrors()
            }
        }
        .cache(
            // Note that you need to add a ResponseInterceptor to make this 100% active.
            // The server response dictates if and when stuff should be cached.
            Cache(
                directory = File(context.cacheDir, "http_cache"),
                maxSize = 50L * 1024L * 1024L // 50 MiB
            )
        )
        .addInterceptor(dynamicRedirectInterceptor)
        .addInterceptor(embed69Interceptor)
        .addInterceptor(redirectInterceptor)
        .addInterceptor(AnubisBypassInterceptor())
        .addInterceptor(http11Interceptor)
        .addInterceptor(fallbackInterceptor)
        .addNetworkInterceptor(Embed69CookieSyncInterceptor())
        // Needs to be build as otherwise the other builders will change this object
        .build()
    return client
}

private val DEFAULT_HEADERS = mapOf("user-agent" to USER_AGENT)

/**
 * Set headers > Set cookies > Default headers > Default Cookies
 * TODO REMOVE AND REPLACE WITH NICEHTTP
 */
fun getHeaders(
    headers: Map<String, String>,
    cookie: Map<String, String>
): Headers {
    val cookieMap =
        if (cookie.isNotEmpty()) mapOf(
            "Cookie" to cookie.entries.joinToString(" ") {
                "${it.key}=${it.value};"
            }) else mapOf()
    val tempHeaders = (DEFAULT_HEADERS + headers + cookieMap)
    return tempHeaders.toHeaders()
}
