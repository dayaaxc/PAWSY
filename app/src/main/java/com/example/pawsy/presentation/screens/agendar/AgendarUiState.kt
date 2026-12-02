package com.example.pawsy.presentation.screens.agendar

import com.example.pawsy.domain.model.Mascota
import com.example.pawsy.domain.model.Servicio
import com.example.pawsy.util.Constantes
import com.example.pawsy.util.FechaUtil

data class AgendarUiState(
    val listaMascotas: List<Mascota> = emptyList(),
    val listaServicios: List<Servicio> = emptyList(),
    val diasDisponibles: List<String> = FechaUtil.proximosDias(14),
    val mascotaSeleccionada: Mascota? = null,
    val servicioSeleccionado: Servicio? = null,
    val fecha: String = "",
    val hora: String = "",
    val sede: String = Constantes.SEDES[0],
    val observacion: String = "",
    val estaCargando: Boolean = false,
    val estaGuardando: Boolean = false
)
