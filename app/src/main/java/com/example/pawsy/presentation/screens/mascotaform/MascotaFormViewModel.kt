package com.example.pawsy.presentation.screens.mascotaform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.domain.model.Mascota
import com.example.pawsy.domain.usecase.ActualizarMascotaUseCase
import com.example.pawsy.domain.usecase.GetMascotaUseCase
import com.example.pawsy.domain.usecase.InsertarMascotaUseCase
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
class MascotaFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMascotaUseCase: GetMascotaUseCase,
    private val insertarMascotaUseCase: InsertarMascotaUseCase,
    private val actualizarMascotaUseCase: ActualizarMascotaUseCase,
    private val eventBus: UiEventBus
): ViewModel() {
    private val _formState = MutableStateFlow(MascotaFormUiState())
    val formState = _formState.asStateFlow()

    init {
        val mascotaId: String? = savedStateHandle["id"]
        if(!mascotaId.isNullOrEmpty() && mascotaId != "{id}"){
            _formState.update { it.copy(id = mascotaId, estaEditando = true) }
            cargarMascota(mascotaId)
        }
    }

    private fun cargarMascota(id: String){
        viewModelScope.launch {
            _formState.update { it.copy(estaCargando = true) }
            getMascotaUseCase(id)
                .onSuccess { mascota ->
                    _formState.update {
                        it.copy(
                            nombre = mascota.nombre,
                            especie = mascota.especie,
                            raza = mascota.raza,
                            edad = mascota.edad,
                            peso = mascota.peso.toString(),
                            esterilizado = mascota.esterilizado,
                            microchip = mascota.microchip,
                            estaCargando = false
                        )
                    }
                }
                .onFailure { error ->
                    _formState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al cargar mascota", SnackbarTipo.ERROR))
                }
        }
    }

    fun onNombreChange(value: String) = _formState.update { it.copy(nombre = value) }
    fun onEspecieChange(value: String) = _formState.update { it.copy(especie = value) }
    fun onRazaChange(value: String) = _formState.update { it.copy(raza = value) }
    fun onEdadChange(value: String) = _formState.update { it.copy(edad = value) }
    fun onPesoChange(value: String) = _formState.update { it.copy(peso = value) }
    fun onEsterilizadoChange(value: Boolean) = _formState.update { it.copy(esterilizado = value) }
    fun onMicrochipChange(value: String) = _formState.update { it.copy(microchip = value) }

    fun guardarMascota(onSuccess: () -> Unit){
        val state = _formState.value
        if(state.nombre.isBlank() || state.especie.isBlank() || state.raza.isBlank() || state.edad.isBlank() || state.peso.isBlank()){
            viewModelScope.launch {
                eventBus.lanzarEvento(UiEvent.MostrarSnackbar("Completa los campos obligatorios", SnackbarTipo.ERROR))
            }
            return
        }

        val pesoDouble = state.peso.replace(",", ".").toDoubleOrNull()
        if(pesoDouble == null || pesoDouble <= 0 || pesoDouble > 150){
            viewModelScope.launch {
                eventBus.lanzarEvento(UiEvent.MostrarSnackbar("El peso debe ser válido (0 - 150 kg)", SnackbarTipo.ERROR))
            }
            return
        }

        val mascota = Mascota(
            id = state.id.orEmpty(),
            nombre = state.nombre.trim(),
            especie = state.especie,
            raza = state.raza.trim(),
            edad = state.edad.trim(),
            peso = pesoDouble,
            esterilizado = state.esterilizado,
            microchip = state.microchip.trim()
        )

        viewModelScope.launch {
            _formState.update { it.copy(estaCargando = true) }
            val resultado = if(state.estaEditando){
                actualizarMascotaUseCase(state.id!!, mascota)
            }else{
                insertarMascotaUseCase(mascota)
            }

            resultado.onSuccess {
                    _formState.update { it.copy(estaCargando = false) }
                    val mensaje = if(state.estaEditando) "Mascota actualizada con éxito" else "Mascota registrada con éxito"
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.SUCCESS))
                    onSuccess()
                }
                .onFailure { error ->
                    _formState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al guardar mascota", SnackbarTipo.ERROR))
                }
        }
    }

    fun cancelar(onSuccess: () -> Unit){
        onSuccess()
    }
}
