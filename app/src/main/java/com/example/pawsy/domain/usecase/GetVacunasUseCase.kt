package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Vacuna
import com.example.pawsy.domain.repository.VacunaRepository
import javax.inject.Inject

class GetVacunasUseCase @Inject constructor(private val repository: VacunaRepository) {
    suspend operator fun invoke(usuarioId: String): Result<List<Vacuna>> = repository.getVacunas(usuarioId)
}
