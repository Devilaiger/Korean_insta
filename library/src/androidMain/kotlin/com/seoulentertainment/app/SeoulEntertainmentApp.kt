package com.seoulentertainment.app

import android.content.Context

class SeoulEntertainmentApp {
    companion object {
        var context: Context? = null
            set(value) {
                field = value
                if (value != null) {
                    try {
                        val clazz = Class.forName("com.seoulentertainment.app.SeoulEntertainmentApplication")
                        val companionField = clazz.getField("Companion")
                        val comp = companionField.get(null)
                        val method = comp.javaClass.getMethod("setApplicationContext", Class.forName("android.content.Context"))
                        method.invoke(comp, value)
                    } catch (e: Throwable) {
                        android.util.Log.e("DataStoreDebug", "Failed to setApplicationContext on SeoulEntertainmentApplication via reflection", e)
                    }
                }
            }

        tailrec fun Context.getActivity(): android.app.Activity? {
            return when (this) {
                is android.app.Activity -> this
                is android.content.ContextWrapper -> baseContext.getActivity()
                else -> null
            }
        }

        private val companionObj: Any? by lazy {
            try {
                val clazz = Class.forName("com.seoulentertainment.app.SeoulEntertainmentApplication")
                val companionField = clazz.getField("Companion")
                companionField.get(null)
            } catch (e: Throwable) {
                null
            }
        }

        fun <T : Any> getKeyClass(path: String, valueType: Class<T>): T? {
            try {
                val comp = companionObj ?: run {
                    android.util.Log.e("DataStoreDebug", "getKeyClass: companionObj was null for path=$path")
                    return null
                }
                val stringClass = Class.forName("java.lang.String")
                val classClass = Class.forName("java.lang.Class")
                val method = comp.javaClass.getMethod("getKeyClass", stringClass, classClass)
                return method.invoke(comp, path, valueType) as? T
            } catch (e: Throwable) {
                android.util.Log.e("DataStoreDebug", "getKeyClass via reflection failed for path=$path", e)
                return null
            }
        }

        fun <T : Any> setKeyClass(path: String, value: T) {
            try {
                val comp = companionObj ?: return
                val stringClass = Class.forName("java.lang.String")
                val objectClass = Class.forName("java.lang.Object")
                val method = comp.javaClass.getMethod("setKeyClass", stringClass, objectClass)
                method.invoke(comp, path, value)
            } catch (e: Throwable) {
                // Ignore
            }
        }

        fun removeKeys(folder: String): Int? {
            try {
                val comp = companionObj ?: return null
                val stringClass = Class.forName("java.lang.String")
                val method = comp.javaClass.getMethod("removeKeys", stringClass)
                return method.invoke(comp, folder) as? Int
            } catch (e: Throwable) {
                return null
            }
        }

        fun <T> setKey(path: String, value: T) {
            try {
                val comp = companionObj ?: run {
                    android.util.Log.e("DataStoreDebug", "setKey: companionObj was null for path=$path")
                    return
                }
                val stringClass = Class.forName("java.lang.String")
                val objectClass = Class.forName("java.lang.Object")
                val method = comp.javaClass.getMethod("setKey", stringClass, objectClass)
                method.invoke(comp, path, value)
            } catch (e: Throwable) {
                android.util.Log.e("DataStoreDebug", "setKey via reflection failed for path=$path", e)
            }
        }

        fun <T> setKey(folder: String, path: String, value: T) {
            try {
                val comp = companionObj ?: run {
                    android.util.Log.e("DataStoreDebug", "setKeyFolder: companionObj was null for path=$path")
                    return
                }
                val stringClass = Class.forName("java.lang.String")
                val objectClass = Class.forName("java.lang.Object")
                val method = comp.javaClass.getMethod("setKey", stringClass, stringClass, objectClass)
                method.invoke(comp, folder, path, value)
            } catch (e: Throwable) {
                android.util.Log.e("DataStoreDebug", "setKeyFolder via reflection failed for path=$path", e)
            }
        }

        @Suppress("UNCHECKED_CAST")
        fun <T : Any> getKey(path: String, valueType: Class<T>): T? {
            return getKeyClass(path, valueType)
        }

        inline fun <reified T : Any> getKey(path: String, defVal: T?): T? = getKey(path, T::class.java) ?: defVal
        inline fun <reified T : Any> getKey(path: String): T? = getKey(path, T::class.java)
        inline fun <reified T : Any> getKey(folder: String, path: String): T? = getKey("$folder/$path", T::class.java)
        inline fun <reified T : Any> getKey(folder: String, path: String, defVal: T?): T? = getKey("$folder/$path", T::class.java) ?: defVal

        @Suppress("UNCHECKED_CAST")
        fun getKeys(folder: String): List<String>? {
            try {
                val comp = companionObj ?: return null
                val stringClass = Class.forName("java.lang.String")
                val method = comp.javaClass.getMethod("getKeys", stringClass)
                return method.invoke(comp, folder) as? List<String>
            } catch (e: Throwable) {
                return null
            }
        }

        fun removeKey(folder: String, path: String) {
            try {
                val comp = companionObj ?: return
                val stringClass = Class.forName("java.lang.String")
                val method = comp.javaClass.getMethod("removeKey", stringClass, stringClass)
                method.invoke(comp, folder, path)
            } catch (e: Throwable) {
                // Ignore
            }
        }

        fun removeKey(path: String) {
            try {
                val comp = companionObj ?: return
                val stringClass = Class.forName("java.lang.String")
                val method = comp.javaClass.getMethod("removeKey", stringClass)
                method.invoke(comp, path)
            } catch (e: Throwable) {
                // Ignore
            }
        }

        fun openBrowser(url: String, fallbackWebView: Boolean = false, fragment: Any? = null) {
            try {
                val comp = companionObj ?: return
                val stringClass = Class.forName("java.lang.String")
                val booleanClass = java.lang.Boolean.TYPE
                val fragmentClass = Class.forName("androidx.fragment.app.Fragment")
                val method = comp.javaClass.getMethod("openBrowser", stringClass, booleanClass, fragmentClass)
                method.invoke(comp, url, fallbackWebView, fragment)
            } catch (e: Throwable) {
                // Ignore
            }
        }

        fun openBrowser(url: String, activity: Any?) {
            try {
                val comp = companionObj ?: return
                val stringClass = Class.forName("java.lang.String")
                val activityClass = Class.forName("androidx.fragment.app.FragmentActivity")
                val method = comp.javaClass.getMethod("openBrowser", stringClass, activityClass)
                method.invoke(comp, url, activity)
            } catch (e: Throwable) {
                // Ignore
            }
        }
    }
}
