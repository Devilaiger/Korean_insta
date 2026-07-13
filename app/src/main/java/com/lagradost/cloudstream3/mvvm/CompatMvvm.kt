package com.lagradost.cloudstream3.mvvm

import com.seoulentertainment.app.mvvm.logError as hostLogError
import com.seoulentertainment.app.mvvm.safeApiCall as hostSafeApiCall

sealed class Resource<out T> {
    data class Success<out T>(val value: T) : Resource<T>()
    data class Failure(
        val isNetworkError: Boolean,
        val errorString: String,
    ) : Resource<Nothing>()

    data class Loading(val url: String? = null) : Resource<Nothing>()

    companion object {
        fun <T> fromResult(result: Result<T>) : Resource<T> {
            val value = result.getOrNull()
            return if(value != null) {
                Success(value)
            } else {
                throwAbleToResource(result.exceptionOrNull() ?: Exception("this should not be possible"))
            }
        }
    }
}

fun logError(throwable: Throwable) {
    hostLogError(throwable)
}

private fun <T> com.seoulentertainment.app.mvvm.Resource<T>.toCompat(): Resource<T> {
    return when (this) {
        is com.seoulentertainment.app.mvvm.Resource.Success -> Resource.Success(this.value)
        is com.seoulentertainment.app.mvvm.Resource.Failure -> Resource.Failure(this.isNetworkError, this.errorString)
        is com.seoulentertainment.app.mvvm.Resource.Loading -> Resource.Loading(this.url)
    }
}

fun <T> throwAbleToResource(throwable: Throwable): Resource<T> {
    return com.seoulentertainment.app.mvvm.throwAbleToResource<T>(throwable).toCompat()
}

fun <T> safeFail(throwable: Throwable): Resource<T> {
    return throwAbleToResource(throwable)
}

suspend fun <T> safeApiCall(
    apiCall: suspend () -> T,
): Resource<T> = hostSafeApiCall(apiCall).toCompat()

suspend fun <T> safeAsync(
    apiCall: suspend () -> T,
): T? {
    return try {
        apiCall()
    } catch (e: Throwable) {
        logError(e)
        null
    }
}

fun <T> safe(apiCall: () -> T): T? {
    return com.seoulentertainment.app.mvvm.safe(apiCall)
}

