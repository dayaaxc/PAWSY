package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Cita
import com.example.pawsy.domain.repository.CitaRepository
import javax.inject.Inject

class GetCitaUseCase @Inject constructor(private val repository: CitaRepository) {
    suspend operator fun invoke(id: String): Result<Cita> = repository.getCitaById(id)
}
