package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.repository.VacunaRepository
import javax.inject.Inject

class EliminarVacunaUseCase @Inject constructor(private val repository: VacunaRepository) {
    suspend operator fun invoke(id: String): Result<Unit> = repository.eliminarVacuna(id)
}
