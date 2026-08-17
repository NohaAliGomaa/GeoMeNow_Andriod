package com.noha.geoarlearning.data.geomenow.mapper

import com.noha.geoarlearning.data.geomenow.remote.ApiResult
import com.noha.geoarlearning.data.geomenow.remote.mock.MockAssetNotFoundException
import com.noha.geoarlearning.domain.geomenow.result.DataError
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import java.io.IOException

/**
 * Maps transport [ApiResult] + thrown I/O failures into domain [DataResult].
 */
object DataResultMapper {

    fun <T> fromApi(result: ApiResult<T>): DataResult<T> = when (result) {
        is ApiResult.Success -> DataResult.Success(result.data, result.meta)
        is ApiResult.Failure -> DataResult.Error(
            DataError.Api(result.error, result.httpStatus)
        )
    }

    suspend fun <T> safeCall(block: suspend () -> ApiResult<T>): DataResult<T> {
        return try {
            fromApi(block())
        } catch (error: MockAssetNotFoundException) {
            DataResult.Error(
                DataError.Network(
                    message = "Unable to load data. Please try again.",
                    cause = error
                )
            )
        } catch (error: IOException) {
            DataResult.Error(
                DataError.Network(
                    message = "Network unavailable. Check your connection.",
                    cause = error
                )
            )
        } catch (error: Exception) {
            DataResult.Error(
                DataError.Unknown(
                    message = "Something went wrong. Please try again.",
                    cause = error
                )
            )
        }
    }
}
