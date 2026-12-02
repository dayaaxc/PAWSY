package com.example.pawsy.data.repository

import com.example.pawsy.data.local.LocalStorage
import com.example.pawsy.domain.model.Vacuna
import com.example.pawsy.domain.repository.VacunaRepository
import java.util.UUID
import javax.inject.Inject

// Historial sanitario guardado en el celular
class VacunaRepositoryImpl @Inject constructor(
    private val storage: LocalStorage
) : VacunaRepository {

    private val clave = "vacunas"

    override suspend fun getVacunas(usuarioId: String): Result<List<Vacuna>> = runCatching {
        storage.leerLista(clave, Vacuna::class.java).filter { it.usuarioId == usuarioId }
    }

    override suspend fun insertarVacuna(vacuna: Vacuna): Result<Unit> = runCatching {
        val lista = storage.leerLista(clave, Vacuna::class.java)
        lista.add(vacuna.copy(id = UUID.randomUUID().toString()))
        storage.guardarLista(clave, lista)
    }

    override suspend fun eliminarVacuna(id: String): Result<Unit> = runCatching {
        val lista = storage.leerLista(clave, Vacuna::class.java)
        storage.guardarLista(clave, lista.filter { it.id != id })
    }
}
