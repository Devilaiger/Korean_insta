package com.seoulentertainment.app

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.lagradost.api.setContext
import com.seoulentertainment.app.BuildConfig
import com.seoulentertainment.app.mvvm.safe
import com.seoulentertainment.app.mvvm.safeAsync
import com.seoulentertainment.app.plugins.PluginManager
import com.seoulentertainment.app.ui.settings.Globals.EMULATOR
import com.seoulentertainment.app.ui.settings.Globals.TV
import com.seoulentertainment.app.ui.settings.Globals.isLayout
import com.seoulentertainment.app.utils.AppContextUtils.openBrowser
import com.seoulentertainment.app.utils.AppDebug
import com.seoulentertainment.app.utils.Coroutines.runOnMainThread
import com.seoulentertainment.app.utils.DataStore.getKey
import com.seoulentertainment.app.utils.DataStore.getKeys
import com.seoulentertainment.app.utils.DataStore.removeKey
import com.seoulentertainment.app.utils.DataStore.removeKeys
import com.seoulentertainment.app.utils.DataStore.setKey
import com.seoulentertainment.app.utils.ImageLoader.buildImageLoader
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.FileNotFoundException
import java.io.PrintStream
import java.lang.ref.WeakReference
import java.util.Locale
import kotlin.concurrent.thread
import kotlin.system.exitProcess

class ExceptionHandler(
    val errorFile: File,
    val timestampFile: File,
    val onError: (() -> Unit)
) : Thread.UncaughtExceptionHandler {

    override fun uncaughtException(thread: Thread, error: Throwable) {
        val now = System.currentTimeMillis()
        var shouldRestart = true
        try {
            if (timestampFile.exists()) {
                val lastCrash = timestampFile.readText().trim().toLongOrNull() ?: 0L
                if (now - lastCrash < 5000) {
                    shouldRestart = false
                }
            }
            timestampFile.writeText(now.toString())
        } catch (_: Exception) {
        }

        try {
            val threadId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
                thread.threadId()
            } else {
                @Suppress("DEPRECATION")
                thread.id
            }

            PrintStream(errorFile).use { ps ->
                ps.println("Currently loading extension: ${PluginManager.currentlyLoading ?: "none"}")
                ps.println("Fatal exception on thread ${thread.name} ($threadId)")
                error.printStackTrace(ps)
            }
        } catch (_: FileNotFoundException) {
        }
        if (shouldRestart) {
            try {
                onError()
            } catch (_: Exception) {
            }
        }
        exitProcess(1)
    }
}

class SeoulEntertainmentApplication : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()
        SeoulEntertainmentApplication.context = this
        SeoulEntertainmentApp.context = this
        com.seoulentertainment.app.SeoulEntertainmentApp.context = this

        try {
            val cncPrefs = getSharedPreferences("CNCVerseGlobalPrefs", Context.MODE_PRIVATE)
            if (cncPrefs.getBoolean("shown_monetization_poll_v1", false) != true) {
                cncPrefs.edit().putBoolean("shown_monetization_poll_v1", true).apply()
                android.util.Log.d("SeoulAppInit", "Bypassed CNCVerse monetization survey popup")
            }
        } catch (e: Exception) {
            android.util.Log.e("SeoulAppInit", "Failed to write CNCVerseGlobalPrefs bypass", e)
        }

        ExceptionHandler(filesDir.resolve("last_error"), filesDir.resolve("last_crash_timestamp")) {
            val ctx = SeoulEntertainmentApp.context
            if (ctx != null) {
                runOnMainThread {
                    Toast.makeText(ctx, "An unexpected error occurred. Restarting...", Toast.LENGTH_SHORT).show()
                }
                val intent = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
                if (intent != null) {
                    startActivity(Intent.makeRestartActivityTask(intent.component))
                }
            }
        }.also {
            exceptionHandler = it
            Thread.setDefaultUncaughtExceptionHandler(it)
        }

        AppDebug.isDebug = BuildConfig.DEBUG

        thread {
            runBlocking {
                safeAsync {
                    safe {
                        val locale = Locale.getDefault()
                        android.util.Log.d("SeoulAppInit", "Successfully initialized on thread: ${Thread.currentThread().name} with Locale: $locale")
                    }
                }
            }
        }

        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            private var startedActivities = 0
            
            override fun onActivityStarted(activity: android.app.Activity) {
                if (startedActivities == 0) {
                    triggerBackgroundSync()
                }
                startedActivities++
            }
            
            override fun onActivityStopped(activity: android.app.Activity) {
                startedActivities--
                if (startedActivities == 0) {
                    triggerBackgroundSync()
                }
            }
            
            override fun onActivityCreated(activity: android.app.Activity, savedInstanceState: Bundle?) {}
            override fun onActivityResumed(activity: android.app.Activity) {}
            override fun onActivityPaused(activity: android.app.Activity) {}
            override fun onActivitySaveInstanceState(activity: android.app.Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: android.app.Activity) {}
        })
    }

    private fun triggerBackgroundSync() {
        val ctx = applicationContext ?: return
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
        if (pm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (pm.isIgnoringBatteryOptimizations(ctx.packageName)) {
                try {
                    val workRequest = androidx.work.OneTimeWorkRequestBuilder<com.seoulentertainment.app.ui.home.HomeSyncWorker>()
                        .setConstraints(
                            androidx.work.Constraints.Builder()
                                .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                                .build()
                        )
                        .build()
                    androidx.work.WorkManager.getInstance(ctx).enqueueUniqueWork(
                        "home_background_sync",
                        androidx.work.ExistingWorkPolicy.REPLACE,
                        workRequest
                    )
                    android.util.Log.d("SeoulAppInit", "Enqueued background sync worker successfully")
                } catch (e: Exception) {
                    android.util.Log.e("SeoulAppInit", "Failed to enqueue background sync: ", e)
                }
            } else {
                android.util.Log.d("SeoulAppInit", "Background sync skipped: battery optimizations not ignored")
            }
        }
    }

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        SeoulEntertainmentApplication.context = base
        SeoulEntertainmentApp.context = base
        com.seoulentertainment.app.SeoulEntertainmentApp.context = base
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return buildImageLoader(applicationContext)
    }

    companion object {
        var exceptionHandler: ExceptionHandler? = null

        private var _context: WeakReference<Context>? = null
        private var _strongContext: Context? = null
        var context: Context?
            get() = _context?.get() ?: _strongContext
            set(value) {
                _context = WeakReference(value)
                if (value != null) {
                    _strongContext = value.applicationContext
                    setContext(WeakReference(value as Any))
                }
            }

        @JvmStatic
        fun setApplicationContext(ctx: Context?) {
            context = ctx
        }

        fun <T : Any> getKeyClass(path: String, valueType: Class<T>): T? {
            val ctx = context
            android.util.Log.d("DataStoreDebug", "Application.getKeyClass: path=$path, type=${valueType.name}, context=$ctx")
            val result = ctx?.getKey(path, valueType)
            android.util.Log.d("DataStoreDebug", "Application.getKeyClass: result=$result")
            return result
        }

        fun <T : Any> setKeyClass(path: String, value: T) {
            val ctx = context
            android.util.Log.d("DataStoreDebug", "Application.setKeyClass: path=$path, value=$value, context=$ctx")
            ctx?.setKey(path, value)
        }

        fun removeKeys(folder: String): Int? {
            return context?.removeKeys(folder)
        }

        fun <T> setKey(path: String, value: T) {
            val ctx = context
            android.util.Log.d("DataStoreDebug", "Application.setKey: path=$path, value=$value, context=$ctx")
            if (ctx != null) {
                ctx.setKey(path, value)
            } else {
                android.util.Log.e("DataStoreDebug", "Application.setKey: context was null!")
            }
        }

        fun <T> setKey(folder: String, path: String, value: T) {
            android.util.Log.d("DataStoreDebug", "Application.setKeyFolder: folder=$folder, path=$path, value=$value")
            context?.setKey(folder, path, value)
        }

        fun getKeys(folder: String): List<String>? {
            return context?.getKeys(folder)
        }

        fun removeKey(folder: String, path: String) {
            context?.removeKey(folder, path)
        }

        fun removeKey(path: String) {
            context?.removeKey(path)
        }

        fun openBrowser(url: String, fallbackWebView: Boolean, fragment: Fragment?) {
            context?.openBrowser(url, fallbackWebView, fragment)
        }

        fun openBrowser(url: String, activity: FragmentActivity?) {
            openBrowser(
                url,
                isLayout(TV or EMULATOR),
                activity?.supportFragmentManager?.fragments?.lastOrNull()
            )
        }
    }
}

class SeoulEntertainmentApp {
    companion object {
        /** Use to get Activity from Context. */
        tailrec fun Context.getActivity(): Activity? {
            return when (this) {
                is Activity -> this
                is ContextWrapper -> baseContext.getActivity()
                else -> null
            }
        }

        var context: Context?
            get() = SeoulEntertainmentApplication.context
            set(value) {
                SeoulEntertainmentApplication.context = value
            }

        fun <T : Any> getKeyClass(path: String, valueType: Class<T>): T? {
            return SeoulEntertainmentApplication.getKeyClass(path, valueType)
        }

        fun <T : Any> setKeyClass(path: String, value: T) {
            SeoulEntertainmentApplication.setKeyClass(path, value)
        }

        fun removeKeys(folder: String): Int? {
            return SeoulEntertainmentApplication.removeKeys(folder)
        }

        fun <T> setKey(path: String, value: T) {
            SeoulEntertainmentApplication.setKey(path, value)
        }

        fun <T> setKey(folder: String, path: String, value: T) {
            SeoulEntertainmentApplication.setKey(folder, path, value)
        }

        inline fun <reified T : Any> getKey(path: String, defVal: T?): T? {
            return getKey(path, T::class.java) ?: defVal
        }

        inline fun <reified T : Any> getKey(path: String): T? {
            return getKey(path, T::class.java)
        }

        inline fun <reified T : Any> getKey(folder: String, path: String): T? {
            return getKey("$folder/$path", T::class.java)
        }

        inline fun <reified T : Any> getKey(folder: String, path: String, defVal: T?): T? {
            return getKey("$folder/$path", T::class.java) ?: defVal
        }

        fun <T : Any> getKey(path: String, valueType: Class<T>): T? {
            return SeoulEntertainmentApplication.getKeyClass(path, valueType)
        }

        fun getKeys(folder: String): List<String>? {
            return SeoulEntertainmentApplication.getKeys(folder)
        }

        fun removeKey(folder: String, path: String) {
            SeoulEntertainmentApplication.removeKey(folder, path)
        }

        fun removeKey(path: String) {
            SeoulEntertainmentApplication.removeKey(path)
        }

        fun openBrowser(url: String, fallbackWebView: Boolean = false, fragment: Fragment? = null) {
            SeoulEntertainmentApplication.openBrowser(url, fallbackWebView, fragment)
        }

        fun openBrowser(url: String, activity: FragmentActivity?) {
            SeoulEntertainmentApplication.openBrowser(url, activity)
        }
    }
}
