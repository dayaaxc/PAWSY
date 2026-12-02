package com.example.pawsy.presentation.screens.vacunaform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.domain.model.Vacuna
import com.example.pawsy.domain.usecase.GetMascotaUseCase
import com.example.pawsy.domain.usecase.InsertarVacunaUseCase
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
class VacunaFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMascotaUseCase: GetMascotaUseCase,
    private val insertarVacunaUseCase: InsertarVacunaUseCase,
    private val sesionManager: SesionManager,
    private val eventBus: UiEventBus
): ViewModel() {

    private val _formState = MutableStateFlow(VacunaFormUiState(fechaAplicacion = FechaUtil.hoy()))
    val formState = _formState.asStateFlow()

    init {
        val mascotaId: String = savedStateHandle["mascotaId"] ?: ""
        _formState.update { it.copy(mascotaId = mascotaId) }
        cargarMascota(mascotaId)
    }

    private fun cargarMascota(id: String){
        viewModelScope.launch {
            _formState.update { it.copy(estaCargando = true) }
            getMascotaUseCase(id)
                .onSuccess { mascota ->
                    _formState.update { it.copy(mascotaNombre = mascota.nombre, estaCargando = false) }
                }
                .onFailure { error ->
                    _formState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al cargar mascota", SnackbarTipo.ERROR))
                }
        }
    }

    fun onNombreChange(value: String) = _formState.update { it.copy(nombre = value) }
    fun onTipoChange(value: String) = _formState.update { it.copy(tipo = value) }
    fun onFechaAplicacionChange(value: String) = _formState.update { it.copy(fechaAplicacion = value) }
    fun onProximaDosisChange(value: String) = _formState.update { it.copy(proximaDosis = value) }
    fun onVeterinarioChange(value: String) = _formState.update { it.copy(veterinario = value) }
    fun onObservacionChange(value: String) = _formState.update { it.copy(observacion = value) }

    fun guardar(onSuccess: () -> Unit){
        val state = _formState.value
        if(state.nombre.isBlank() || state.tipo.isBlank() || state.fechaAplicacion.isBlank()){
            viewModelScope.launch {
                eventBus.lanzarEvento(UiEvent.MostrarSnackbar("Nombre, tipo y fecha de aplicación son obligatorios", SnackbarTipo.ERROR))
            }
            return
        }
        if(state.proximaDosis.isNotBlank() && state.proximaDosis <= state.fechaAplicacion){
            viewModelScope.launch {
                eventBus.lanzarEvento(UiEvent.MostrarSnackbar("La próxima dosis debe ser posterior a la aplicación", SnackbarTipo.ERROR))
            }
            return
        }

        val vacuna = Vacuna(
            usuarioId = sesionManager.usuarioId(),
            mascotaId = state.mascotaId,
            mascotaNombre = state.mascotaNombre,
            nombre = state.nombre.trim(),
            tipo = state.tipo,
            fechaAplicacion = state.fechaAplicacion,
            proximaDosis = state.proximaDosis,
            veterinario = state.veterinario.trim(),
            observacion = state.observacion.trim()
        )

        viewModelScope.launch {
            _formState.update { it.copy(estaCargando = true) }
            insertarVacunaUseCase(vacuna)
                .onSuccess {
                    _formState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar("Registro sanitario guardado", SnackbarTipo.SUCCESS))
                    onSuccess()
                }
                .onFailure { error ->
                    _formState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al guardar", SnackbarTipo.ERROR))
                }
        }
    }
}
