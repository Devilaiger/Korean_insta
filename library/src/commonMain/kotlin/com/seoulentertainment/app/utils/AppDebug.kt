package com.seoulentertainment.app.utils

import com.seoulentertainment.app.InternalAPI
import kotlin.concurrent.Volatile

@InternalAPI
object AppDebug {
    @Volatile
    var isDebug: Boolean = false
}
