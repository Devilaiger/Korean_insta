package com.lagradost.cloudstream3.utils

import android.content.Context

abstract class UiText {
    abstract fun asString(context: Context): String

    class DynamicString(val value: String) : UiText() {
        override fun asString(context: Context): String = value
    }

    class StringResource(val resId: Int, vararg val args: Any) : UiText() {
        override fun asString(context: Context): String = context.getString(resId, *args)
    }
}
