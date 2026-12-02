package com.example.pawsy.data.remote.dto

import com.example.pawsy.domain.model.Cita
import com.example.pawsy.util.EstadoCita

// Cita tal como la devuelve la Lambda (POST /agendar, GET /citas, PUT /citas/{id}, GET /historial)
data class CitaDto(
    val id: String?,
    val usuarioId: String?,
    val mascotaId: String?,
    val mascotaNombre: String?,
    val servicioId: String?,
    val servicioNombre: String?,
    val fecha: String?,
    val hora: String?,
    val notas: String?,
    val estado: String?,
    // Campos extra que la app envía; si la Lambda no los guarda llegan en null
    val precio: Double?,
    val sede: String?,
    val codigo: String?
){
    fun toDomain(): Cita {
        val idCita = id.orEmpty()
        return Cita(
            id = idCita,
            usuarioId = usuarioId.orEmpty(),
            mascotaId = mascotaId.orEmpty(),
            mascotaNombre = mascotaNombre.orEmpty(),
            servicio = servicioNombre.orEmpty(),
            precio = precio ?: 0.0,
            fecha = fecha.orEmpty(),
            hora = hora.orEmpty(),
            sede = sede.orEmpty(),
            observacion = notas.orEmpty(),
            estado = EstadoCita.desdeApi(estado),
            // Si la API no guarda un código, se arma uno a partir del id para el QR
            codigo = if (!codigo.isNullOrBlank()) codigo else "PAWSY-" + idCita.take(5).uppercase(),
            calificada = false
        )
    }
}
