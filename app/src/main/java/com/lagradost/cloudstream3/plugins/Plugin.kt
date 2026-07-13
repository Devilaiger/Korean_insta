package com.lagradost.cloudstream3.plugins

import android.content.Context
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.utils.ExtractorApi

abstract class Plugin : com.seoulentertainment.app.plugins.Plugin() {
    fun registerMainAPI(element: MainAPI) {
        super.registerMainAPI(com.lagradost.cloudstream3.MainAPIProxy(element))
    }

    fun registerExtractorAPI(element: ExtractorApi) {
        super.registerExtractorAPI(com.lagradost.cloudstream3.utils.ExtractorApiProxy(element))
    }
}

abstract class BasePlugin : com.seoulentertainment.app.plugins.BasePlugin() {
    fun registerMainAPI(element: MainAPI) {
        super.registerMainAPI(com.lagradost.cloudstream3.MainAPIProxy(element))
    }

    fun registerExtractorAPI(element: ExtractorApi) {
        super.registerExtractorAPI(com.lagradost.cloudstream3.utils.ExtractorApiProxy(element))
    }
}

@Suppress("unused")
@Target(AnnotationTarget.CLASS)
annotation class CloudstreamPlugin

