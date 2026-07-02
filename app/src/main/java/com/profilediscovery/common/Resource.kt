package com.profilediscovery.common

/**
 * Generic wrapper used by every Repository -> ViewModel call so the UI layer
 * can render Loading / Success / Error states consistently across the app
 * (auth, profile, and discovery API calls all flow through this).
 */
sealed class Resource<out T> {
    object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}

/** Common, human-readable error mapping used by repositories. */
object ErrorMapper {
    fun map(throwable: Throwable): String = when (throwable) {
        is java.net.UnknownHostException -> "No internet connection. Please check your network."
        is java.net.SocketTimeoutException -> "Request timed out. Please try again."
        is retrofit2.HttpException -> "Server error (${throwable.code()}). Please try again later."
        else -> throwable.localizedMessage ?: "Something went wrong. Please try again."
    }
}
