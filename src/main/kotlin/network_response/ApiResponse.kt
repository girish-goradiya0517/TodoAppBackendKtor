package com.girish.network_response

@kotlinx.serialization.Serializable
data class ApiResponse<T>(
    val resCode: Int,
    val resMsg: String,
    val data: T? = null,
    val isError: Boolean = false
)
