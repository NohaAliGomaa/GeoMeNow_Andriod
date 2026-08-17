package com.noha.geoarlearning.data.geomenow.remote

import com.noha.geoarlearning.domain.geomenow.model.common.ApiError
import com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta

/**
 * Transport-agnostic API result.
 * MockApiService and a future Retrofit implementation both return this type
 * so repositories do not need to change.
 */
sealed class ApiResult<out T> {
    data class Success<T>(
        val data: T,
        val meta: PaginationMeta? = null,
        val httpStatus: Int = 200
    ) : ApiResult<T>()

    data class Failure(
        val error: ApiError,
        val httpStatus: Int = 400
    ) : ApiResult<Nothing>()
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data), meta, httpStatus)
    is ApiResult.Failure -> this
}
