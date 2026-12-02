package com.example.pawsy.data.remote.dto

data class ApiResponseDto<T>(
    val success : Boolean,
    val data: T,
    val message: String?,
    val timestamp: String?
)
