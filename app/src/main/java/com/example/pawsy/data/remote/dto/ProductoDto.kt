package com.example.pawsy.data.remote.dto

import com.example.pawsy.domain.model.Producto

// Producto tal como lo devuelve GET /tienda
data class ProductoDto(
    val id: String?,
    val nombre: String?,
    val descripcion: String?,
    val precio: Double?,
    val stock: Int?,
    val categoria: String?,
    // Opcional: si la tabla PawsyProductos no lo tiene, llega en null
    val recetaRequerida: Boolean?
){
    fun toDomain(): Producto {
        return Producto(
            id = id.orEmpty(),
            nombre = nombre.orEmpty(),
            categoria = categoria.orEmpty(),
            descripcion = descripcion.orEmpty(),
            precio = precio ?: 0.0,
            stock = stock ?: 0,
            recetaRequerida = recetaRequerida ?: false
        )
    }
}
