package com.example.pawsy.data.remote.dto

// Reserva creada que devuelve POST /tienda en "data"
data class ReservaDto(
    val id: String?,
    val usuarioId: String?,
    val items: List<ReservaItemDto>?,
    val total: Double?,
    val estado: String?,
    val fecha: String?
)
