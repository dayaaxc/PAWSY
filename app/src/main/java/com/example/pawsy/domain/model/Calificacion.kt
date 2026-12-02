package com.example.pawsy.domain.model

data class Calificacion(
    val id: String = "",
    val citaId: String,
    val usuarioId: String,
    val estrellas: Int,
    val destacados: List<String>,
    val comentario: String
)
