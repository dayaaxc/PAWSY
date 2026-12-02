package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.ItemCarrito
import com.example.pawsy.domain.repository.ProductoRepository
import javax.inject.Inject

class ReservarProductosUseCase @Inject constructor(private val repository: ProductoRepository) {
    suspend operator fun invoke(usuarioId: String, carrito: List<ItemCarrito>): Result<Unit> = repository.reservar(usuarioId, carrito)
}
