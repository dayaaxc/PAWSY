package com.example.pawsy.data.remote.dto

data class MascotaInsertarDto(
    val nombre: String,
    val especie: String,
    val raza: String,
    val edad: String,
    val peso: Double,
    val esterilizado: Boolean,
    val microchip: String
)
