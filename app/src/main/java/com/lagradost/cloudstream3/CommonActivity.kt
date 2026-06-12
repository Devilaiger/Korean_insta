package com.lagradost.cloudstream3

import android.app.Activity

object CommonActivity {
    @JvmStatic
    val activity: Activity?
        get() = com.seoulentertainment.app.CommonActivity.activity

    @JvmStatic
    fun showToast(message: String?, duration: Int? = null) {
        com.seoulentertainment.app.CommonActivity.showToast(message, duration)
    }

    @JvmStatic
    fun showToast(message: Int, duration: Int? = null) {
        com.seoulentertainment.app.CommonActivity.showToast(message, duration)
    }
}
