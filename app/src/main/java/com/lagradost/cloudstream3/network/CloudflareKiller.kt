package com.lagradost.cloudstream3.network

import okhttp3.Interceptor
import okhttp3.Response

class CloudflareKiller : Interceptor {
    private val base = com.seoulentertainment.app.network.CloudflareKiller()

    val savedCookies: MutableMap<String, Map<String, String>>
        get() = base.savedCookies

    override fun intercept(chain: Interceptor.Chain): Response {
        return base.intercept(chain)
    }
}
