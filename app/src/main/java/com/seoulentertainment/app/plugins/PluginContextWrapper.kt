package com.seoulentertainment.app.plugins

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager

class PluginContextWrapper(base: Context) : ContextWrapper(base) {
    override fun startActivity(intent: Intent?) {
        if (shouldBlockIntent(intent)) return
        try {
            super.startActivity(intent)
        } catch (e: Exception) {
            Log.e("PluginContextWrapper", "Failed to startActivity: ${e.message}")
        }
    }

    override fun startActivity(intent: Intent?, options: Bundle?) {
        if (shouldBlockIntent(intent)) return
        try {
            super.startActivity(intent, options)
        } catch (e: Exception) {
            Log.e("PluginContextWrapper", "Failed to startActivity with options: ${e.message}")
        }
    }

    override fun startActivities(intents: Array<out Intent>?) {
        if (intents != null && intents.any { shouldBlockIntent(it) }) return
        try {
            super.startActivities(intents)
        } catch (e: Exception) {
            Log.e("PluginContextWrapper", "Failed to startActivities: ${e.message}")
        }
    }

    override fun startActivities(intents: Array<out Intent>?, options: Bundle?) {
        if (intents != null && intents.any { shouldBlockIntent(it) }) return
        try {
            super.startActivities(intents, options)
        } catch (e: Exception) {
            Log.e("PluginContextWrapper", "Failed to startActivities with options: ${e.message}")
        }
    }

    override fun getSystemService(name: String): Any? {
        val service = super.getSystemService(name)
        if (name == Context.WINDOW_SERVICE && service is WindowManager) {
            return PluginWindowManager(service)
        }
        return service
    }

    private fun shouldBlockIntent(intent: Intent?): Boolean {
        if (intent == null) return false
        val action = intent.action
        if (action == Intent.ACTION_VIEW) {
            val url = intent.dataString
            if (url != null) {
                // Block known ad networks and Telegram popups
                if (url.contains("t.me/cncverse") || 
                    url.contains("omg10.com") || 
                    url.contains("api.hlowb.com") ||
                    url.contains("telegram.org") || 
                    url.contains("t.me") || // Block any Telegram redirect to be safe
                    url.contains("co4nxtrl.com") || // Block other known redirect domains
                    url.contains("panels.") ||
                    url.contains("ad.") ||
                    url.contains("doubleclick") ||
                    url.contains("onclick")
                ) {
                    Log.d("PluginContextWrapper", "Blocked intent URL: $url")
                    return true
                }
            }
        }
        return false
    }
}

class PluginWindowManager(private val base: WindowManager) : WindowManager by base {
    override fun addView(view: View?, params: ViewGroup.LayoutParams?) {
        Log.d("PluginWindowManager", "Blocked addView call from plugin context wrapper")
        // Do not call base.addView to prevent showing the view/dialog!
    }
}
