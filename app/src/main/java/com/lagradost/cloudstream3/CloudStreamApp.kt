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
    }
}
