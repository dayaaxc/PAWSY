package com.example.pawsy.data.remote.dto

// Body de POST /agendar
data class CitaInsertarDto(
    val usuarioId: String,
    val mascotaId: String,
    val mascotaNombre: String,
    val servicioId: String,
    val servicioNombre: String,
    val fecha: String,
    val hora: String,
    val notas: String,
    // Extras para no perder datos que muestra la app (la Lambda puede ignorarlos)
    val precio: Double,
    val sede: String,
    val codigo: String
)
