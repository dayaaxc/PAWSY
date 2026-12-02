package com.example.pawsy.presentation.screens.calificar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.domain.model.Calificacion
import com.example.pawsy.domain.usecase.GetCitaUseCase
import com.example.pawsy.domain.usecase.InsertarCalificacionUseCase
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
class CalificarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCitaUseCase: GetCitaUseCase,
    private val insertarCalificacionUseCase: InsertarCalificacionUseCase,
    private val sesionManager: SesionManager,
    private val eventBus: UiEventBus
): ViewModel() {

    private val _calificarState = MutableStateFlow(CalificarUiState())
    val calificarState = _calificarState.asStateFlow()

    private val citaId: String = savedStateHandle["citaId"] ?: ""

    init {
        cargarCita()
    }

    private fun cargarCita(){
        viewModelScope.launch {
            _calificarState.update { it.copy(estaCargando = true) }
            getCitaUseCase(citaId)
                .onSuccess { cita -> _calificarState.update { it.copy(cita = cita, estaCargando = false) } }
                .onFailure { error ->
                    _calificarState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al cargar la cita", SnackbarTipo.ERROR))
                }
        }
    }

    fun onEstrellasChange(valor: Int) = _calificarState.update { it.copy(estrellas = valor) }
    fun onComentarioChange(valor: String) = _calificarState.update { it.copy(comentario = valor) }

    fun onDestacadoClick(opcion: String){
        _calificarState.update {
            val lista = if (it.destacados.contains(opcion)) it.destacados - opcion else it.destacados + opcion
            it.copy(destacados = lista)
        }
    }

    fun enviar(onSuccess: () -> Unit){
        val state = _calificarState.value
        if (state.estrellas == 0) {
            viewModelScope.launch {
                eventBus.lanzarEvento(UiEvent.MostrarSnackbar("Selecciona de 1 a 5 estrellas", SnackbarTipo.ERROR))
            }
            return
        }

        val calificacion = Calificacion(
            citaId = citaId,
            usuarioId = sesionManager.usuarioId(),
            estrellas = state.estrellas,
            destacados = state.destacados,
            comentario = state.comentario.trim()
        )

        viewModelScope.launch {
            _calificarState.update { it.copy(estaCargando = true) }
            insertarCalificacionUseCase(calificacion)
                .onSuccess {
                    _calificarState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar("¡Gracias por tu calificación!", SnackbarTipo.SUCCESS))
                    onSuccess()
                }
                .onFailure { error ->
                    _calificarState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al enviar", SnackbarTipo.ERROR))
                }
        }
    }
}
