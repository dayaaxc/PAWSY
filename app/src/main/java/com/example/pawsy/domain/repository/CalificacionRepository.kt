package com.example.pawsy.domain.repository

import com.example.pawsy.domain.model.Calificacion

interface CalificacionRepository {
    suspend fun insertarCalificacion(calificacion: Calificacion): Result<Unit>
}
