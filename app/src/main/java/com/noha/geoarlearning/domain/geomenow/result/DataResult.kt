package com.noha.geoarlearning.domain.geomenow.result

import com.noha.geoarlearning.domain.geomenow.model.common.ApiError
import com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta

/**
 * Domain-facing result returned by repositories.
 * Independent of HTTP / mock / Retrofit transport details.
 */
sealed class DataResult<out T> {
    data class Success<T>(
        val data: T,
        val meta: PaginationMeta? = null
    ) : DataResult<T>()

    data class Error(
        val error: DataError
    ) : DataResult<Nothing>()
}

sealed class DataError {
    data class Api(
        val apiError: ApiError,
        val httpStatus: Int
    ) : DataError()

    data class Network(
        val message: String,
        val cause: Throwable? = null
    ) : DataError()

    data class Unknown(
        val message: String,
        val cause: Throwable? = null
    ) : DataError()

    val userMessage: String
        get() = when (this) {
            is Api -> apiError.message
            is Network -> message
            is Unknown -> message
        }

    val code: String
        get() = when (this) {
            is Api -> apiError.code
            is Network -> "network_error"
            is Unknown -> "unknown_error"
        }
}

inline fun <T, R> DataResult<T>.map(transform: (T) -> R): DataResult<R> = when (this) {
    is DataResult.Success -> DataResult.Success(transform(data), meta)
    is DataResult.Error -> this
}

inline fun <T> DataResult<T>.onSuccess(block: (T) -> Unit): DataResult<T> {
    if (this is DataResult.Success) block(data)
    return this
}

inline fun <T> DataResult<T>.onError(block: (DataError) -> Unit): DataResult<T> {
    if (this is DataResult.Error) block(error)
    return this
}

fun <T> DataResult<T>.getOrNull(): T? = (this as? DataResult.Success)?.data

fun <T> DataResult<T>.errorOrNull(): DataError? = (this as? DataResult.Error)?.error
