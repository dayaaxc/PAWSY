package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Vacuna
import com.example.pawsy.domain.repository.VacunaRepository
import javax.inject.Inject

class InsertarVacunaUseCase @Inject constructor(private val repository: VacunaRepository) {
    suspend operator fun invoke(vacuna: Vacuna): Result<Unit> = repository.insertarVacuna(vacuna)
}
