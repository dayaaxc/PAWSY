package com.example.pawsy.domain.model

data class Mascota(
    val id: String = "",
    val nombre: String,
    val especie: String,
    val raza: String,
    val edad: String,
    val peso: Double,
    val esterilizado: Boolean,
    val microchip: String
)
