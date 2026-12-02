package com.example.pawsy.presentation.screens.tienda

import com.example.pawsy.domain.model.ItemCarrito
import com.example.pawsy.domain.model.Producto

data class TiendaUiState(
    val listaProductos: List<Producto> = emptyList(),
    val query: String = "",
    val categoriaSeleccionada: String = "Todos",
    val carrito: List<ItemCarrito> = emptyList(),
    val mostrarCarrito: Boolean = false,
    val estaCargando: Boolean = false,
    val estaReservando: Boolean = false
) {
    val categorias: List<String>
        get() = listOf("Todos") + listaProductos.map { it.categoria }.distinct()

    val productosFiltrados: List<Producto>
        get() = listaProductos.filter { producto ->
            (categoriaSeleccionada == "Todos" || producto.categoria == categoriaSeleccionada) &&
                    (query.isBlank() || producto.nombre.contains(query, ignoreCase = true) ||
                            producto.descripcion.contains(query, ignoreCase = true))
        }

    val cantidadCarrito: Int
        get() = carrito.sumOf { it.cantidad }

    val totalCarrito: Double
        get() = carrito.sumOf { it.producto.precio * it.cantidad }
}
