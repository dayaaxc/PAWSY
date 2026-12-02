package com.example.pawsy.domain.model

data class Cita(
    val id: String = "",
    val usuarioId: String,
    val mascotaId: String,
    val mascotaNombre: String,
    val servicio: String,
    val precio: Double,
    val fecha: String,
    val hora: String,
    val sede: String,
    val observacion: String,
    val estado: String = "PROGRAMADA",   // PROGRAMADA | ATENDIDA | CANCELADA
    val codigo: String = "",
    val calificada: Boolean = false
)
