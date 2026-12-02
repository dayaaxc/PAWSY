package com.example.pawsy.presentation.screens.inicio

import com.example.pawsy.domain.model.Cita
import com.example.pawsy.domain.model.Mascota
import com.example.pawsy.domain.model.Vacuna

data class InicioUiState(
    val nombreUsuario: String = "",
    val listaMascotas: List<Mascota> = emptyList(),
    val proximaCita: Cita? = null,
    val alertas: List<Vacuna> = emptyList(),
    val estaCargando: Boolean = false
)
