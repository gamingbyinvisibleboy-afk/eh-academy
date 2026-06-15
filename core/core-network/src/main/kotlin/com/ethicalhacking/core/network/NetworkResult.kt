package com.ethicalhacking.core.network

sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val code: Int, val message: String) : NetworkResult<Nothing>()
    data object Loading : NetworkResult<Nothing>()

    val isSuccess get() = this is Success
    val dataOrNull get() = (this as? Success)?.data
}

suspend fun <T> safeApiCall(call: suspend () -> T): NetworkResult<T> = try {
    NetworkResult.Success(call())
} catch (e: retrofit2.HttpException) {
    NetworkResult.Error(e.code(), e.message())
} catch (e: Exception) {
    NetworkResult.Error(-1, e.message ?: "Unknown error")
}
