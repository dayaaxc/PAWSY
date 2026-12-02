package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Servicio
import com.example.pawsy.domain.repository.ServicioRepository
import javax.inject.Inject

class GetServiciosUseCase @Inject constructor(private val repository: ServicioRepository) {
    suspend operator fun invoke(): Result<List<Servicio>> = repository.getServicios()
}
