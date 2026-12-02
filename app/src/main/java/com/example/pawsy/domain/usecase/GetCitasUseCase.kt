package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Cita
import com.example.pawsy.domain.repository.CitaRepository
import javax.inject.Inject

class GetCitasUseCase @Inject constructor(private val repository: CitaRepository) {
    suspend operator fun invoke(usuarioId: String): Result<List<Cita>> = repository.getCitas(usuarioId)
}
