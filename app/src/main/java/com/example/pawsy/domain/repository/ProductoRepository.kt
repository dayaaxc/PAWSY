package com.example.pawsy.domain.repository

import com.example.pawsy.domain.model.ItemCarrito
import com.example.pawsy.domain.model.Producto

interface ProductoRepository {
    suspend fun getProductos(): Result<List<Producto>>
    suspend fun reservar(usuarioId: String, carrito: List<ItemCarrito>): Result<Unit>
}
