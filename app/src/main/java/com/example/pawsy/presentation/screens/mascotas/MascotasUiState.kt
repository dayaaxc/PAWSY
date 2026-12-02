package com.example.pawsy.presentation.screens.mascotas

import com.example.pawsy.domain.model.Mascota
import com.example.pawsy.domain.model.Vacuna

data class MascotasUiState(
    val listaMascotas: List<Mascota> = emptyList(),
    val mascotaSeleccionada: Mascota? = null,
    val listaVacunas: List<Vacuna> = emptyList(),
    val filtro: String = "Todo",
    val estaCargando: Boolean = false,
    val mostrarConfirmacionEliminar: Boolean = false,
    val vacunaAEliminar: Vacuna? = null
)
