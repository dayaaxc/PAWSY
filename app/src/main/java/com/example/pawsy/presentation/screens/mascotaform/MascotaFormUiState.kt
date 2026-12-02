package com.example.pawsy.presentation.screens.mascotaform

data class MascotaFormUiState(
    val id: String? = null,
    val nombre: String = "",
    val especie: String = "",
    val raza: String = "",
    val edad: String = "",
    val peso: String = "",
    val esterilizado: Boolean = false,
    val microchip: String = "",
    val estaCargando : Boolean = false,
    val estaEditando : Boolean = false
)
