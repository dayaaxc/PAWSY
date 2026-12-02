package com.example.pawsy.presentation.screens.cita

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.domain.usecase.CambiarEstadoCitaUseCase
import com.example.pawsy.domain.usecase.GetCitaUseCase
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
class CitaDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCitaUseCase: GetCitaUseCase,
    private val cambiarEstadoCitaUseCase: CambiarEstadoCitaUseCase,
    private val eventBus: UiEventBus
): ViewModel() {

    private val _detalleState = MutableStateFlow(CitaDetalleUiState())
    val detalleState = _detalleState.asStateFlow()

    private val citaId: String? = savedStateHandle["id"]

    fun cargarCita(){
        val id = citaId ?: return
        viewModelScope.launch {
            _detalleState.update { it.copy(estaCargando = true) }
            getCitaUseCase(id)
                .onSuccess { cita -> _detalleState.update { it.copy(cita = cita, estaCargando = false) } }
                .onFailure { error ->
                    _detalleState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al cargar la cita", SnackbarTipo.ERROR))
                }
        }
    }

    fun mostrarCancelar() = _detalleState.update { it.copy(mostrarConfirmacionCancelar = true) }
    fun ocultarCancelar() = _detalleState.update { it.copy(mostrarConfirmacionCancelar = false) }

    fun confirmarCancelar(){
        ocultarCancelar()
        cambiarEstado("CANCELADA", "Cita cancelada")
    }

    // Simula que recepción escaneó el QR y registró el ingreso (HU02)
    fun registrarCheckIn(){
        cambiarEstado("ATENDIDA", "Check-in registrado. ¡Ya puedes calificar la atención!")
    }

    private fun cambiarEstado(nuevoEstado: String, mensaje: String){
        val cita = _detalleState.value.cita ?: return
        viewModelScope.launch {
            _detalleState.update { it.copy(estaCargando = true) }
            cambiarEstadoCitaUseCase(cita, nuevoEstado)
                .onSuccess {
                    _detalleState.update { it.copy(cita = cita.copy(estado = nuevoEstado), estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.SUCCESS))
                }
                .onFailure { error ->
                    _detalleState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al actualizar la cita", SnackbarTipo.ERROR))
                }
        }
    }
}
