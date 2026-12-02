package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.repository.MascotaRepository
import javax.inject.Inject

class EliminarMascotaUseCase @Inject constructor(private val repository: MascotaRepository) {
    suspend operator fun invoke(id: String): Result<Unit> = repository.eliminarMascota(id)
}
