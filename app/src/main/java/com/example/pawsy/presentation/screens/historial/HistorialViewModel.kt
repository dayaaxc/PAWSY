package com.example.pawsy.presentation.screens.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.domain.usecase.GetCitasUseCase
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
class HistorialViewModel @Inject constructor(
    private val getCitasUseCase: GetCitasUseCase,
    private val sesionManager: SesionManager,
    private val eventBus: UiEventBus
): ViewModel() {

    private val _historialState = MutableStateFlow(HistorialUiState())
    val historialState = _historialState.asStateFlow()

    fun cargarCitas(){
        viewModelScope.launch {
            _historialState.update { it.copy(estaCargando = true) }
            getCitasUseCase(sesionManager.usuarioId())
                .onSuccess { citas ->
                    // Las más recientes primero
                    _historialState.update {
                        it.copy(listaCitas = citas.sortedByDescending { c -> c.fecha + c.hora }, estaCargando = false)
                    }
                }
                .onFailure { error ->
                    _historialState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al cargar historial", SnackbarTipo.ERROR))
                }
        }
    }

    fun cambiarFiltro(filtro: String) = _historialState.update { it.copy(filtro = filtro) }
}
