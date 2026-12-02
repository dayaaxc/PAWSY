package com.example.pawsy.presentation.screens.cita

import com.example.pawsy.domain.model.Cita

data class CitaDetalleUiState(
    val cita: Cita? = null,
    val estaCargando: Boolean = false,
    val mostrarConfirmacionCancelar: Boolean = false
)
