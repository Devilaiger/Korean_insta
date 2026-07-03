package com.lagradost.cloudstream3.utils

import kotlinx.coroutines.*

object Coroutines {
    fun <T> T.main(work: suspend ((T) -> Unit)): Job {
        return with(com.seoulentertainment.app.utils.Coroutines) {
            this@main.main(work)
        }
    }

    fun <T> T.ioSafe(work: suspend (CoroutineScope.(T) -> Unit)): Job {
        return with(com.seoulentertainment.app.utils.Coroutines) {
            this@ioSafe.ioSafe(work)
        }
    }

    suspend fun <T, V> V.ioWorkSafe(work: suspend (CoroutineScope.(V) -> T)): T? {
        return with(com.seoulentertainment.app.utils.Coroutines) {
            this@ioWorkSafe.ioWorkSafe(work)
        }
    }

    suspend fun <T, V> V.ioWork(work: suspend (CoroutineScope.(V) -> T)): T {
        return with(com.seoulentertainment.app.utils.Coroutines) {
            this@ioWork.ioWork(work)
        }
    }

    suspend fun <T, V> V.mainWork(work: suspend (CoroutineScope.(V) -> T)): T {
        return with(com.seoulentertainment.app.utils.Coroutines) {
            this@mainWork.mainWork(work)
        }
    }

    fun runOnMainThread(work: (() -> Unit)) {
        com.seoulentertainment.app.utils.Coroutines.runOnMainThread(work)
    }

    suspend fun <R> runAllAsync(vararg transforms: suspend () -> R): List<R?> {
        return com.seoulentertainment.app.runAllAsync(*transforms)
    }

    suspend fun <R> runAllAsync(transforms: List<suspend () -> R>): List<R?> {
        return com.seoulentertainment.app.runAllAsync(*transforms.toTypedArray())
    }
}

fun getAndUnpack(string: String): String {
    return com.seoulentertainment.app.utils.getAndUnpack(string)
}
