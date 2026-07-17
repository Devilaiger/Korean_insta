package com.lagradost.cloudstream3.utils

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper

object AppUtils {
    val mapper = jacksonObjectMapper()

    fun Any.toJson(): String {
        return mapper.writeValueAsString(this)
    }

    inline fun <reified T : Any> parseJson(value: String): T {
        return parseJsonHelper(value, T::class.java)
    }

    inline fun <reified T : Any> tryParseJson(value: String?): T? {
        return tryParseJsonHelper(value, T::class.java)
    }

    @JvmStatic
    fun <T : Any> parseJsonHelper(value: String, clazz: Class<T>): T {
        return mapper.readValue(value, clazz)
    }

    @JvmStatic
    fun <T : Any> tryParseJsonHelper(value: String?, clazz: Class<T>): T? {
        if (value == null) return null
        return try {
            mapper.readValue(value, clazz)
        } catch (e: Exception) {
            null
        }
    }
}

