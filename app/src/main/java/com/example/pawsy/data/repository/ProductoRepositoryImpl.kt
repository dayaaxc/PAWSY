package com.example.pawsy.data.repository

import com.example.pawsy.data.remote.api.ProductoApiService
import com.example.pawsy.data.remote.dto.ReservaInsertarDto
import com.example.pawsy.data.remote.dto.ReservaItemDto
import com.example.pawsy.data.remote.llamadaSegura
import com.example.pawsy.domain.model.ItemCarrito
import com.example.pawsy.domain.model.Producto
import com.example.pawsy.domain.repository.ProductoRepository
import javax.inject.Inject

// Catálogo y reservas en AWS (Cuenta 2): GET /tienda y POST /tienda
class ProductoRepositoryImpl @Inject constructor(
    private val apiProducto: ProductoApiService
) : ProductoRepository {

    override suspend fun getProductos(): Result<List<Producto>> = runCatching {
        val response = llamadaSegura { apiProducto.getProductos() }
        if (response.success) {
            response.data.orEmpty().map { it.toDomain() }
        } else {
            throw Exception(response.message ?: "Error al cargar productos")
        }
    }

    override suspend fun reservar(usuarioId: String, carrito: List<ItemCarrito>): Result<Unit> = runCatching {
        if (carrito.isEmpty()) throw Exception("El carrito está vacío")

        // 1) Verificar stock con los datos más recientes del servidor
        val productos = getProductos().getOrThrow()
        carrito.forEach { item ->
            val actual = productos.find { it.id == item.producto.id }
                ?: throw Exception("Producto no encontrado: ${item.producto.nombre}")
            if (actual.stock < item.cantidad) throw Exception("Stock insuficiente para ${item.producto.nombre}")
        }

        // 2) Armar el body con los items y el total
        val items = carrito.map { item ->
            ReservaItemDto(
                productoId = item.producto.id,
                nombre = item.producto.nombre,
                cantidad = item.cantidad,
                precioUnitario = item.producto.precio,
                subtotal = item.producto.precio * item.cantidad
            )
        }
        val body = ReservaInsertarDto(
            usuarioId = usuarioId,
            items = items,
            total = items.sumOf { it.subtotal }
        )

        // 3) Registrar la reserva en AWS
        val response = llamadaSegura { apiProducto.reservar(body) }
        if (!response.success) {
            throw Exception(response.message ?: "Error al reservar")
        }
    }
}
