package com.lagradost.cloudstream3

import kotlin.coroutines.cancellation.CancellationException
import com.seoulentertainment.app.amap as hostAmap
import com.seoulentertainment.app.amapIndexed as hostAmapIndexed
import com.seoulentertainment.app.runAllAsync as hostRunAllAsync
import kotlinx.coroutines.runBlocking

@Throws(CancellationException::class)
suspend fun <K, V, R> Map<out K, V>.amap(f: suspend (Map.Entry<K, V>) -> R): List<R> =
    this.hostAmap(f)

@Throws(CancellationException::class)
fun <K, V, R> Map<out K, V>.apmap(f: suspend (Map.Entry<K, V>) -> R): List<R> = runBlocking {
    this@apmap.amap(f)
}

@Throws(CancellationException::class)
suspend fun <A, B> List<A>.amap(f: suspend (A) -> B): List<B> =
    this.hostAmap(f)

@Throws(CancellationException::class)
fun <A, B> List<A>.apmap(f: suspend (A) -> B): List<B> = runBlocking {
    this@apmap.amap(f)
}

@Throws(CancellationException::class)
fun <A, B> List<A>.apmapIndexed(f: suspend (index: Int, A) -> B): List<B> = runBlocking {
    this@apmapIndexed.amapIndexed(f)
}

@Throws(CancellationException::class)
suspend fun <A, B> List<A>.amapIndexed(f: suspend (index: Int, A) -> B): List<B> =
    this.hostAmapIndexed(f)

@Throws(CancellationException::class)
suspend fun <R> runAllAsync(vararg transforms: suspend () -> R): List<R?> =
    hostRunAllAsync(*transforms)

@Throws(CancellationException::class)
suspend fun <R> runAllAsync(transforms: List<suspend () -> R>): List<R?> =
    hostRunAllAsync(*transforms.toTypedArray())
