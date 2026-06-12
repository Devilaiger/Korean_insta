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

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val host = request.url.host

        if (dohHosts.containsKey(host)) {
            return try {
                dohClient.newCall(request).execute()
            } catch (e: IOException) {
                throw e
            }
        }

        try {
            return chain.proceed(request)
        } catch (e: IOException) {
            android.util.Log.d("DnsFallback", "Request failed for $host: ${e.message}. Retrying with Cloudflare DoH...")
            try {
                val response = dohClient.newCall(request).execute()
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

// Backwards compatible constructor, mark as deprecated later
fun buildDefaultClient(context: Context): OkHttpClient {
    return buildDefaultClient(context, false)
}

/** Only use ignoreSSL if you know what you are doing*/
@Prerelease
fun buildDefaultClient(context: Context, ignoreSSL: Boolean = false): OkHttpClient {
    safe { Security.insertProviderAt(Conscrypt.newProvider(), 1) }
    
    lateinit var client: OkHttpClient
    val fallbackInterceptor = DnsFallbackInterceptor { client }

    client = OkHttpClient.Builder()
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
        .addInterceptor(fallbackInterceptor)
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
