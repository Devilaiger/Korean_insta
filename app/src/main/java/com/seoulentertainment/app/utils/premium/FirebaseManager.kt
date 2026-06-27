package com.seoulentertainment.app.utils.premium

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object FirebaseManager {
    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser

    fun isUserLoggedIn(): Boolean {
        return currentUser != null
    }

    suspend fun getJwtToken(forceRefresh: Boolean = false): String? {
        var user = currentUser
        var retries = 0
        while (user == null && retries < 80) {
            delay(100)
            user = currentUser
            retries++
        }
        if (user == null) return null
        return try {
            val tokenResult = user.getIdToken(forceRefresh).awaitTask()
            tokenResult.token
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun logout() {
        auth.signOut()
        PremiumManager.clearCache()
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                continuation.resume(task.result)
            } else {
                continuation.resumeWithException(task.exception ?: RuntimeException("Firebase Task failed"))
            }
        }
    }
}
