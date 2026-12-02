package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Producto
import com.example.pawsy.domain.repository.ProductoRepository
import javax.inject.Inject

class GetProductosUseCase @Inject constructor(private val repository: ProductoRepository) {
    suspend operator fun invoke(): Result<List<Producto>> = repository.getProductos()
}
