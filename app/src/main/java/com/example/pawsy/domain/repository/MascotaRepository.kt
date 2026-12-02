package com.example.pawsy.domain.repository

import com.example.pawsy.domain.model.Mascota

interface MascotaRepository {
    suspend fun getMascotas(): Result<List<Mascota>>
    suspend fun getMascotaById(id: String): Result<Mascota>
    suspend fun insertarMascota(mascota: Mascota): Result<Unit>
    suspend fun actualizarMascota(id: String, mascota: Mascota): Result<Unit>
    suspend fun eliminarMascota(id: String): Result<Unit>
}
