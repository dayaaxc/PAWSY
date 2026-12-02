package com.example.pawsy.data.remote.dto

import com.example.pawsy.domain.model.Mascota

data class MascotaDto(
    val id: String?,
    val nombre: String?,
    val especie: String?,
    val raza: String?,
    val edad: String?,
    val peso: Double?,
    val esterilizado: Boolean?,
    val microchip: String?
){
    fun toDomain(): Mascota {
        return Mascota(
            id = id.orEmpty(),
            nombre = nombre.orEmpty(),
            especie = especie.orEmpty(),
            raza = raza.orEmpty(),
            edad = edad.orEmpty(),
            peso = peso ?: 0.0,
            esterilizado = esterilizado ?: false,
            microchip = microchip.orEmpty()
        )
    }
}
