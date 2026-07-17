package com.lagradost.cloudstream3

import android.app.Application
import android.content.Context

open class CloudStreamApp : Application() {
    companion object {
        @JvmStatic
        var context: Context?
            get() = com.seoulentertainment.app.SeoulEntertainmentApplication.context
            set(value) {
                com.seoulentertainment.app.SeoulEntertainmentApplication.context = value
            }

        inline fun <reified T : Any> getKey(path: String): T? {
            return getKeyHelper(path, T::class.java)
        }

        inline fun <reified T : Any> getKey(path: String, defVal: T?): T? {
            return getKeyHelper(path, defVal, T::class.java)
        }

        inline fun <reified T : Any> getKey(folder: String, path: String): T? {
            return getKeyHelper(folder, path, T::class.java)
        }

        inline fun <reified T : Any> getKey(folder: String, path: String, defVal: T?): T? {
            return getKeyHelper(folder, path, defVal, T::class.java)
        }

        @JvmStatic
        fun <T : Any> getKeyHelper(path: String, clazz: Class<T>): T? {
            val ctx = context ?: return null
            return com.seoulentertainment.app.utils.DataStore.run { ctx.getKey(path, clazz) }
        }

        @JvmStatic
        fun <T : Any> getKeyHelper(path: String, defVal: T?, clazz: Class<T>): T? {
            val ctx = context ?: return defVal
            return com.seoulentertainment.app.utils.DataStore.run { ctx.getKey(path, defVal, clazz) }
        }

        @JvmStatic
        fun <T : Any> getKeyHelper(folder: String, path: String, clazz: Class<T>): T? {
            val ctx = context ?: return null
            return com.seoulentertainment.app.utils.DataStore.run { ctx.getKey(folder, path, clazz) }
        }

        @JvmStatic
        fun <T : Any> getKeyHelper(folder: String, path: String, defVal: T?, clazz: Class<T>): T? {
            val ctx = context ?: return defVal
            return com.seoulentertainment.app.utils.DataStore.run { ctx.getKey(folder, path, defVal, clazz) }
        }


        fun <T> setKey(path: String, value: T) {
            val ctx = context ?: return
            com.seoulentertainment.app.utils.DataStore.run { ctx.setKey(path, value) }
        }

        fun <T> setKey(folder: String, path: String, value: T) {
            val ctx = context ?: return
            com.seoulentertainment.app.utils.DataStore.run { ctx.setKey(folder, path, value) }
        }

        fun removeKey(path: String) {
            val ctx = context ?: return
            com.seoulentertainment.app.utils.DataStore.run { ctx.removeKey(path) }
        }

        fun removeKey(folder: String, path: String) {
            val ctx = context ?: return
            com.seoulentertainment.app.utils.DataStore.run { ctx.removeKey(folder, path) }
        }
    }
}
