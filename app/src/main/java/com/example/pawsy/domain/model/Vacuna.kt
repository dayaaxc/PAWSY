package com.example.pawsy.domain.model

// Registro de trazabilidad sanitaria: vacuna o desparasitación (HU03)
data class Vacuna(
    val id: String = "",
    val usuarioId: String,
    val mascotaId: String,
    val mascotaNombre: String,
    val nombre: String,
    val tipo: String,
    val fechaAplicacion: String,
    val proximaDosis: String,
    val veterinario: String,
    val observacion: String
)
