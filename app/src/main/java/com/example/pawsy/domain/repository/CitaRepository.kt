package com.example.pawsy.domain.repository

import com.example.pawsy.domain.model.Cita

interface CitaRepository {
    suspend fun getCitas(usuarioId: String): Result<List<Cita>>
    suspend fun getCitaById(id: String): Result<Cita>
    suspend fun insertarCita(cita: Cita): Result<Cita>
    suspend fun actualizarEstado(cita: Cita, nuevoEstado: String): Result<Unit>
}
