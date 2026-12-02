package com.example.pawsy.data.remote.dto

// Body de PUT /citas/{id}: {"estado": "COMPLETADA"} o {"estado": "CANCELADA"}
data class CitaEstadoDto(
    val estado: String
)
