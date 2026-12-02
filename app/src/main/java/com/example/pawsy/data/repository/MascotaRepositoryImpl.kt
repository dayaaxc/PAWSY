package com.example.pawsy.data.repository

import com.example.pawsy.data.remote.api.MascotaApiService
import com.example.pawsy.data.remote.dto.MascotaInsertarDto
import com.example.pawsy.domain.model.Mascota
import com.example.pawsy.domain.repository.MascotaRepository
import com.example.pawsy.data.remote.llamadaSegura
import javax.inject.Inject

class MascotaRepositoryImpl @Inject constructor(
    private val apiMascota : MascotaApiService
) : MascotaRepository {

    override suspend fun getMascotas(): Result<List<Mascota>> = runCatching {
        val response = apiMascota.getMascotas()
        if(response.success){
            response.data.items.map { it.toDomain() }
        }else{
            throw Exception("Error al cargar mascotas")
        }
    }

    override suspend fun getMascotaById(id: String): Result<Mascota> = runCatching {
        val response = apiMascota.getMascotaById(id)
        if(response.success && response.data != null){
            response.data.toDomain()
        }else{
            throw Exception("No se pudo cargar la mascota")
        }
    }

    override suspend fun insertarMascota(mascota: Mascota): Result<Unit> = runCatching {
        llamadaSegura { apiMascota.insertarMascota(toDto(mascota)) }
    }

    override suspend fun actualizarMascota(id: String, mascota: Mascota): Result<Unit> = runCatching {
        apiMascota.actualizarMascota(id, toDto(mascota))
    }

    override suspend fun eliminarMascota(id: String): Result<Unit> = runCatching {
        val response = apiMascota.eliminarMascota(id)
        if(!response.isSuccessful){
            throw Exception("Error al eliminar mascota")
        }
    }

    private fun toDto(mascota: Mascota): MascotaInsertarDto {
        return MascotaInsertarDto(
            nombre = mascota.nombre,
            especie = mascota.especie,
            raza = mascota.raza,
            edad = mascota.edad,
            peso = mascota.peso,
            esterilizado = mascota.esterilizado,
            microchip = mascota.microchip
        )
    }
}
