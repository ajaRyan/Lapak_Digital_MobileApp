package com.example.nusify.core.common.result

sealed interface NetworkResult<out T> {
    data class Success<out T>(val data: T) : NetworkResult<T>
    data class Error(
        val code: Int? = null,
        val message: String,
        val cause: Throwable? = null
    ) : NetworkResult<Nothing>
    data object Loading : NetworkResult<Nothing>

    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }

    fun isSuccess(): Boolean = this is Success
}

inline fun <T, R> NetworkResult<T>.map(transform: (T) -> R): NetworkResult<R> = when (this) {
    is NetworkResult.Success -> NetworkResult.Success(transform(data))
    is NetworkResult.Error -> this
    is NetworkResult.Loading -> NetworkResult.Loading
}

inline fun <T> NetworkResult<T>.onSuccess(action: (T) -> Unit): NetworkResult<T> {
    if (this is NetworkResult.Success) action(data)
    return this
}

inline fun <T> NetworkResult<T>.onError(action: (NetworkResult.Error) -> Unit): NetworkResult<T> {
    if (this is NetworkResult.Error) action(this)
    return this
}

