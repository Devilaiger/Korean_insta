package com.lagradost.cloudstream3.utils

class Event<T>(val hostEvent: com.seoulentertainment.app.utils.Event<T>) {
    operator fun plusAssign(observer: (T) -> Unit) {
        hostEvent += observer
    }

    operator fun minusAssign(observer: (T) -> Unit) {
        hostEvent -= observer
    }

    operator fun invoke(value: T) {
        hostEvent(value)
    }
}
