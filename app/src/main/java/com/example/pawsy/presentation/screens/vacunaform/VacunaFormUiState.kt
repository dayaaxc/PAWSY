package com.example.pawsy.presentation.screens.vacunaform

data class VacunaFormUiState(
    val mascotaId: String = "",
    val mascotaNombre: String = "",
    val nombre: String = "",
    val tipo: String = "Vacuna",
    val fechaAplicacion: String = "",
    val proximaDosis: String = "",
    val veterinario: String = "",
    val observacion: String = "",
    val estaCargando: Boolean = false
)
