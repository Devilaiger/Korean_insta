package com.lagradost.cloudstream3.utils

import com.seoulentertainment.app.utils.AppUtils as HostAppUtils

object AppUtils {
    fun Any.toJson(): String {
        return HostAppUtils.run { this@toJson.toJson() }
    }

    inline fun <reified T : Any> parseJson(value: String): T {
        return HostAppUtils.parseJson(value)
    }

    inline fun <reified T : Any> tryParseJson(value: String?): T? {
        return HostAppUtils.tryParseJson(value)
    }
}
