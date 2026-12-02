package com.example.pawsy.presentation.screens.historial

import com.example.pawsy.domain.model.Cita

data class HistorialUiState(
    val listaCitas: List<Cita> = emptyList(),
    val filtro: String = "Todas",
    val estaCargando: Boolean = false
) {
    val citasFiltradas: List<Cita>
        get() = when (filtro) {
            "Programadas" -> listaCitas.filter { it.estado == "PROGRAMADA" }
            "Atendidas" -> listaCitas.filter { it.estado == "ATENDIDA" }
            "Canceladas" -> listaCitas.filter { it.estado == "CANCELADA" }
            else -> listaCitas
        }
}
