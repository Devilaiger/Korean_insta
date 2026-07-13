package com.lagradost.cloudstream3.network

import okhttp3.Interceptor
import okhttp3.Response

class WebViewResolver(
    val interceptUrl: Regex,
    val additionalUrls: List<Regex> = emptyList(),
    val userAgent: String? = null,
    val useOkhttp: Boolean = true,
    val script: String? = null,
    val scriptCallback: ((String) -> Unit)? = null,
    val timeout: Long = 60_000L
) : Interceptor {
    private val base = com.seoulentertainment.app.network.WebViewResolver(
        interceptUrl,
        additionalUrls,
        userAgent,
        useOkhttp,
        script,
        scriptCallback,
        timeout
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        return base.intercept(chain)
    }

    suspend fun resolveUsingWebView(
        url: String,
        referer: String? = null,
        method: String = "GET",
        requestCallBack: (okhttp3.Request) -> Boolean = { false },
    ) = base.resolveUsingWebView(url, referer, method, requestCallBack)

    suspend fun resolveUsingWebView(
        url: String,
        referer: String? = null,
        headers: Map<String, String> = emptyMap(),
        method: String = "GET",
        requestCallBack: (okhttp3.Request) -> Boolean = { false },
    ) = base.resolveUsingWebView(url, referer, headers, method, requestCallBack)

    suspend fun resolveUsingWebView(
        request: okhttp3.Request,
        requestCallBack: (okhttp3.Request) -> Boolean = { false }
    ) = base.resolveUsingWebView(request, requestCallBack)
}
