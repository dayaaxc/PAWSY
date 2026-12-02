package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Cita
import com.example.pawsy.domain.repository.CitaRepository
import javax.inject.Inject

class CambiarEstadoCitaUseCase @Inject constructor(private val repository: CitaRepository) {
    suspend operator fun invoke(cita: Cita, nuevoEstado: String): Result<Unit> = repository.actualizarEstado(cita, nuevoEstado)
}
