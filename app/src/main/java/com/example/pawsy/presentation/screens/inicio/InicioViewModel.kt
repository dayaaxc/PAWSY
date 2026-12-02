package com.example.pawsy.presentation.screens.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.domain.usecase.GetCitasUseCase
import com.example.pawsy.domain.usecase.GetMascotasUseCase
import com.example.pawsy.domain.usecase.GetVacunasUseCase
import com.example.pawsy.presentation.common.SnackbarTipo
import com.example.pawsy.presentation.event.UiEvent
import com.example.pawsy.presentation.event.UiEventBus
import com.example.pawsy.util.FechaUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val getMascotasUseCase: GetMascotasUseCase,
    private val getCitasUseCase: GetCitasUseCase,
    private val getVacunasUseCase: GetVacunasUseCase,
    private val sesionManager: SesionManager,
    private val eventBus: UiEventBus
): ViewModel() {

    private val _inicioStates = MutableStateFlow(InicioUiState())
    val inicioStates = _inicioStates.asStateFlow()

    fun cargarDatos(){
        val usuarioId = sesionManager.usuarioId()
        viewModelScope.launch {
            _inicioStates.update { it.copy(estaCargando = true, nombreUsuario = sesionManager.nombre()) }

            getMascotasUseCase()
                .onSuccess { mascotas -> _inicioStates.update { it.copy(listaMascotas = mascotas) } }
                .onFailure { error -> mostrarError(error.message ?: "Error al cargar mascotas") }

            // Próxima cita: la más cercana que siga PROGRAMADA desde hoy
            getCitasUseCase(usuarioId)
                .onSuccess { citas ->
                    val hoy = FechaUtil.hoy()
                    val proxima = citas
                        .filter { it.estado == "PROGRAMADA" && it.fecha >= hoy }
                        .sortedBy { it.fecha + it.hora }
                        .firstOrNull()
                    _inicioStates.update { it.copy(proximaCita = proxima) }
                }
                .onFailure { error -> mostrarError(error.message ?: "Error al cargar citas") }

            // Alertas automáticas (HU03): dosis vencidas o que vencen en los próximos 30 días
            getVacunasUseCase(usuarioId)
                .onSuccess { vacunas ->
                    // Solo de mascotas que siguen registradas en AWS
                    val idsMascotas = _inicioStates.value.listaMascotas.map { it.id }
                    val alertas = vacunas
                        .filter { it.mascotaId in idsMascotas }
                        .filter { it.proximaDosis.isNotBlank() }
                        .filter { (FechaUtil.diasHasta(it.proximaDosis) ?: 999) <= 30 }
                        .sortedBy { it.proximaDosis }
                    _inicioStates.update { it.copy(alertas = alertas) }
                }
                .onFailure { error -> mostrarError(error.message ?: "Error al cargar alertas") }

            _inicioStates.update { it.copy(estaCargando = false) }
        }
    }

    private suspend fun mostrarError(mensaje: String) {
        eventBus.lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.ERROR))
    }
}
