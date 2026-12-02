package com.example.pawsy.domain.model

data class Producto(
    val id: String,
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val precio: Double,
    val stock: Int,
    val recetaRequerida: Boolean
)
