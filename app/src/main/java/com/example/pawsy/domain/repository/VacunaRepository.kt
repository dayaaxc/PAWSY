package com.example.pawsy.domain.repository

import com.example.pawsy.domain.model.Vacuna

interface VacunaRepository {
    suspend fun getVacunas(usuarioId: String): Result<List<Vacuna>>
    suspend fun insertarVacuna(vacuna: Vacuna): Result<Unit>
    suspend fun eliminarVacuna(id: String): Result<Unit>
}
