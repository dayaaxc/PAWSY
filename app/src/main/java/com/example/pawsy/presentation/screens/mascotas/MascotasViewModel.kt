package com.example.pawsy.presentation.screens.mascotas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.domain.model.Mascota
import com.example.pawsy.domain.model.Vacuna
import com.example.pawsy.domain.usecase.EliminarMascotaUseCase
import com.example.pawsy.domain.usecase.EliminarVacunaUseCase
import com.example.pawsy.domain.usecase.GetMascotasUseCase
import com.example.pawsy.domain.usecase.GetVacunasUseCase
import com.example.pawsy.presentation.common.SnackbarTipo
import com.example.pawsy.presentation.event.UiEvent
import com.example.pawsy.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MascotasViewModel @Inject constructor(
    private val getMascotasUseCase: GetMascotasUseCase,
    private val getVacunasUseCase: GetVacunasUseCase,
    private val eliminarMascotaUseCase: EliminarMascotaUseCase,
    private val eliminarVacunaUseCase: EliminarVacunaUseCase,
    private val sesionManager: SesionManager,
    private val eventBus: UiEventBus
): ViewModel() {

    private val _mascotasState = MutableStateFlow(MascotasUiState())
    val mascotasState = _mascotasState.asStateFlow()

    fun cargarDatos(){
        val usuarioId = sesionManager.usuarioId()
        viewModelScope.launch {
            _mascotasState.update { it.copy(estaCargando = true) }

            getMascotasUseCase()
                .onSuccess { mascotas ->
                    // Mantiene la mascota seleccionada (si aún existe), si no toma la primera
                    val idActual = _mascotasState.value.mascotaSeleccionada?.id
                    val seleccion = mascotas.find { it.id == idActual } ?: mascotas.firstOrNull()
                    _mascotasState.update { it.copy(listaMascotas = mascotas, mascotaSeleccionada = seleccion) }
                }
                .onFailure { error ->
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al cargar mascotas", SnackbarTipo.ERROR))
                }

            getVacunasUseCase(usuarioId)
                .onSuccess { vacunas ->
                    _mascotasState.update { it.copy(listaVacunas = vacunas.sortedByDescending { v -> v.fechaAplicacion }) }
                }
                .onFailure { error ->
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al cargar historial", SnackbarTipo.ERROR))
                }

            _mascotasState.update { it.copy(estaCargando = false) }
        }
    }

    fun seleccionarMascota(mascota: Mascota) = _mascotasState.update { it.copy(mascotaSeleccionada = mascota) }
    fun cambiarFiltro(filtro: String) = _mascotasState.update { it.copy(filtro = filtro) }

    // --- Eliminar mascota ---
    fun mostrarEliminar() = _mascotasState.update { it.copy(mostrarConfirmacionEliminar = true) }
    fun ocultarEliminar() = _mascotasState.update { it.copy(mostrarConfirmacionEliminar = false) }

    fun confirmarEliminarMascota(){
        val mascota = _mascotasState.value.mascotaSeleccionada ?: return
        viewModelScope.launch {
            ocultarEliminar()
            _mascotasState.update { it.copy(estaCargando = true) }
            eliminarMascotaUseCase(mascota.id)
                .onSuccess {
                    _mascotasState.update { it.copy(mascotaSeleccionada = null) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar("${mascota.nombre} fue eliminado", SnackbarTipo.SUCCESS))
                    cargarDatos()
                }
                .onFailure { error ->
                    _mascotasState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al eliminar", SnackbarTipo.ERROR))
                }
        }
    }

    // --- Eliminar registro sanitario ---
    fun pedirEliminarVacuna(vacuna: Vacuna) = _mascotasState.update { it.copy(vacunaAEliminar = vacuna) }
    fun ocultarEliminarVacuna() = _mascotasState.update { it.copy(vacunaAEliminar = null) }

    fun confirmarEliminarVacuna(){
        val vacuna = _mascotasState.value.vacunaAEliminar ?: return
        viewModelScope.launch {
            ocultarEliminarVacuna()
            eliminarVacunaUseCase(vacuna.id)
                .onSuccess {
                    _mascotasState.update { state -> state.copy(listaVacunas = state.listaVacunas.filter { it.id != vacuna.id }) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar("Registro eliminado", SnackbarTipo.SUCCESS))
                }
                .onFailure { error ->
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al eliminar", SnackbarTipo.ERROR))
                }
        }
    }
}
