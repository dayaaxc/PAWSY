package com.example.pawsy.data.repository

import com.example.pawsy.data.local.LocalStorage
import com.example.pawsy.domain.model.Calificacion
import com.example.pawsy.domain.model.Cita
import com.example.pawsy.domain.repository.CalificacionRepository
import java.util.UUID
import javax.inject.Inject

class CalificacionRepositoryImpl @Inject constructor(
    private val storage: LocalStorage
) : CalificacionRepository {

    override suspend fun insertarCalificacion(calificacion: Calificacion): Result<Unit> = runCatching {
        if (calificacion.estrellas !in 1..5) throw Exception("La calificación debe ser de 1 a 5 estrellas")

        val lista = storage.leerLista("calificaciones", Calificacion::class.java)
        lista.add(calificacion.copy(id = UUID.randomUUID().toString()))
        storage.guardarLista("calificaciones", lista)

        // Marca la cita como calificada
        val citas = storage.leerLista("citas", Cita::class.java)
        storage.guardarLista("citas", citas.map { if (it.id == calificacion.citaId) it.copy(calificada = true) else it })
    }
}
