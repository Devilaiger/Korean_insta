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
        if (!host.contains("embed69", ignoreCase = true)) return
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
        if (!host.contains("embed69", ignoreCase = true)) return emptyList()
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
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val originalUrl = request.url
        val host = originalUrl.host

        if (host.equals("rezka.ag", ignoreCase = true) || host.endsWith(".rezka.ag", ignoreCase = true)) {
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

            android.util.Log.d("MirrorRedirect", "Redirecting request from $host to $newHost")
            return chain.proceed(newRequest)
        }

        return chain.proceed(request)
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
        .addInterceptor(embed69Interceptor)
        .addInterceptor(redirectInterceptor)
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
