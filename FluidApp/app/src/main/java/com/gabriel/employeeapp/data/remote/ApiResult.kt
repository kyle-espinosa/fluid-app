package com.gabriel.employeeapp.data.remote

import retrofit2.Response

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val code: Int? = null, val message: String? = null, val exception: Throwable? = null) : ApiResult<Nothing>()
    object Loading : ApiResult<Nothing>()
}

inline fun <T> safeApiCall(call: () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(call())
    } catch (e: Exception) {
        // Handle GSON "End of input" which often happens on successful 200/204 empty responses
        // when the body is empty but the method return type is an object.
        if (e.message?.contains("End of input") == true || 
            e is java.io.EOFException || 
            e.cause is java.io.EOFException) {
            @Suppress("UNCHECKED_CAST")
            ApiResult.Success(null as T)
        } else {
            ApiResult.Error(exception = e, message = e.message)
        }
    }
}
