package com.example.pawsy.data.remote.dto

// Body de POST /tienda
data class ReservaInsertarDto(
    val usuarioId: String,
    val items: List<ReservaItemDto>,
    val total: Double
)
