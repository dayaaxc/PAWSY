package com.example.pawsy.data.remote.dto

// Cada producto del carrito dentro de "items" en POST /tienda
data class ReservaItemDto(
    val productoId: String,
    val nombre: String,
    val cantidad: Int,
    val precioUnitario: Double,
    val subtotal: Double
)
