package com.example.pawsy.data.repository

import com.example.pawsy.data.local.LocalStorage
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.data.remote.api.CitaApiService
import com.example.pawsy.data.remote.dto.ApiResponseDto
import com.example.pawsy.data.remote.dto.CitaDto
import com.example.pawsy.data.remote.dto.CitaEstadoDto
import com.example.pawsy.data.remote.dto.CitaInsertarDto
import com.example.pawsy.data.remote.llamadaSegura
import com.example.pawsy.domain.model.Calificacion
import com.example.pawsy.domain.model.Cita
import com.example.pawsy.domain.repository.CitaRepository
import com.example.pawsy.domain.repository.ServicioRepository
import com.example.pawsy.util.EstadoCita
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import kotlin.random.Random

// Citas en AWS (Cuenta 2): /agendar, /citas, /citas/{id}, /historial
class CitaRepositoryImpl @Inject constructor(
    private val apiCita: CitaApiService,
    private val servicioRepository: ServicioRepository,
    private val sesionManager: SesionManager,
    private val storage: LocalStorage
) : CitaRepository {

    // Todas las citas del usuario = activas (/citas) + finalizadas (/historial)
    override suspend fun getCitas(usuarioId: String): Result<List<Cita>> = runCatching {
        val (activas, historial) = coroutineScope {
            val activasAsync = async { llamadaSegura { apiCita.getCitas(usuarioId) } }
            val historialAsync = async { llamadaSegura { apiCita.getHistorial(usuarioId) } }
            activasAsync.await() to historialAsync.await()
        }
        val lista = validarLista(activas, "Error al cargar citas") +
                validarLista(historial, "Error al cargar historial")

        completar(lista.distinctBy { it.id })
    }

    // La API no tiene GET /citas/{id}: se busca dentro de las citas del usuario logueado
    override suspend fun getCitaById(id: String): Result<Cita> = runCatching {
        getCitas(sesionManager.usuarioId()).getOrThrow().find { it.id == id }
            ?: throw Exception("No se encontró la cita")
    }

    override suspend fun insertarCita(cita: Cita): Result<Cita> = runCatching {
        // Una mascota no puede tener dos citas programadas a la misma hora
        val activas = validarLista(
            llamadaSegura { apiCita.getCitas(cita.usuarioId) },
            "Error al validar el horario"
        )
        val ocupado = activas.any {
            it.mascotaId == cita.mascotaId && it.fecha == cita.fecha && it.hora == cita.hora
        }
        if (ocupado) throw Exception("Tu mascota ya tiene una cita en ese horario")

        // El modelo Cita guarda el nombre del servicio; el id se busca en el catálogo
        val servicioId = servicioRepository.getServicios().getOrNull()
            ?.find { it.nombre == cita.servicio }?.id.orEmpty()

        val body = CitaInsertarDto(
            usuarioId = cita.usuarioId,
            mascotaId = cita.mascotaId,
            mascotaNombre = cita.mascotaNombre,
            servicioId = servicioId,
            servicioNombre = cita.servicio,
            fecha = cita.fecha,
            hora = cita.hora,
            notas = cita.observacion,
            precio = cita.precio,
            sede = cita.sede,
            codigo = "PAWSY-" + Random.nextInt(10000, 99999)
        )

        val response = llamadaSegura { apiCita.agendarCita(body) }
        if (!response.success || response.data == null) {
            throw Exception(response.message ?: "No se pudo agendar la cita")
        }
        val creada = response.data.toDomain()
        // Si la Lambda no devuelve los campos extra, se completan con lo que envió la app
        creada.copy(
            precio = if (creada.precio > 0) creada.precio else cita.precio,
            sede = creada.sede.ifBlank { cita.sede },
            codigo = if (response.data.codigo.isNullOrBlank()) body.codigo else creada.codigo
        )
    }

    override suspend fun actualizarEstado(cita: Cita, nuevoEstado: String): Result<Unit> = runCatching {
        val body = CitaEstadoDto(estado = EstadoCita.haciaApi(nuevoEstado))
        val response = llamadaSegura { apiCita.actualizarEstado(cita.id, body) }
        if (!response.success) {
            throw Exception(response.message ?: "Error al actualizar la cita")
        }
    }

    private fun validarLista(response: ApiResponseDto<List<CitaDto>>, error: String): List<Cita> {
        if (!response.success) throw Exception(response.message ?: error)
        return response.data.orEmpty().map { it.toDomain() }
    }

    // Rellena el precio (desde el catálogo de servicios) y si la cita ya fue calificada (local)
    private suspend fun completar(citas: List<Cita>): List<Cita> {
        val servicios = servicioRepository.getServicios().getOrNull().orEmpty()
        val calificadas = storage.leerLista("calificaciones", Calificacion::class.java)
            .map { it.citaId }
            .toSet()

        return citas.map { cita ->
            val precio = if (cita.precio > 0) cita.precio
            else servicios.find { it.nombre == cita.servicio }?.precio ?: 0.0
            cita.copy(precio = precio, calificada = cita.id in calificadas)
        }
    }
}
