package com.example.nusify.core.common.result

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean? = null,
    val message: String? = null,
    val data: T? = null,
    val errors: List<String>? = null
) {
    fun toNetworkResult(): NetworkResult<T> {
        return if (success == true || (success == null && data != null)) {
            if (data != null) {
                NetworkResult.Success(data)
            } else {
                NetworkResult.Error(message = message ?: "Empty response payload")
            }
        } else {
            val combinedError = errors?.takeIf { it.isNotEmpty() }?.joinToString("; ")
                ?: message
                ?: "Request failed"
            NetworkResult.Error(message = combinedError)
        }
    }
}
