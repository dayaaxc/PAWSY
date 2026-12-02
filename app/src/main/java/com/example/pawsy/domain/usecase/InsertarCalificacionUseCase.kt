package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Calificacion
import com.example.pawsy.domain.repository.CalificacionRepository
import javax.inject.Inject

class InsertarCalificacionUseCase @Inject constructor(private val repository: CalificacionRepository) {
    suspend operator fun invoke(calificacion: Calificacion): Result<Unit> = repository.insertarCalificacion(calificacion)
}
