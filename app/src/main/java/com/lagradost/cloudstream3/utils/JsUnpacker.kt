package com.lagradost.cloudstream3.utils

class JsUnpacker(packedJS: String?) {
    private val base = com.seoulentertainment.app.utils.JsUnpacker(packedJS)

    fun detect(): Boolean = base.detect()
    fun unpack(): String? = base.unpack()
}
