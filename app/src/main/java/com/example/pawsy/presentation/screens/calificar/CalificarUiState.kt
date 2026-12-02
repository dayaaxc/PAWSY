package com.example.pawsy.presentation.screens.calificar

import com.example.pawsy.domain.model.Cita

data class CalificarUiState(
    val cita: Cita? = null,
    val estrellas: Int = 0,
    val destacados: List<String> = emptyList(),
    val comentario: String = "",
    val estaCargando: Boolean = false
)
