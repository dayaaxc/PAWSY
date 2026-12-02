package com.example.pawsy.presentation.screens.registro

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.domain.usecase.RegistroUseCase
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
class RegistroViewModel @Inject constructor(
    private val registroUseCase: RegistroUseCase,
    private val sesionManager: SesionManager,
    private val eventBus: UiEventBus
): ViewModel() {

    private val _registroState = MutableStateFlow(RegistroUiState())
    val registroState = _registroState.asStateFlow()

    fun onNombreChange(value: String) = _registroState.update { it.copy(nombre = value) }
    fun onCorreoChange(value: String) = _registroState.update { it.copy(correo = value) }
    fun onTelefonoChange(value: String) = _registroState.update { it.copy(telefono = value) }
    fun onPasswordChange(value: String) = _registroState.update { it.copy(password = value) }
    fun onConfirmarChange(value: String) = _registroState.update { it.copy(confirmarPassword = value) }

    private fun mostrarError(mensaje: String) {
        viewModelScope.launch {
            eventBus.lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.ERROR))
        }
    }

    fun registrar(onSuccess: () -> Unit){
        val state = _registroState.value
        if(state.nombre.isBlank() || state.correo.isBlank() || state.telefono.isBlank() || state.password.isBlank()){
            mostrarError("Todos los campos son obligatorios")
            return
        }
        if(!Patterns.EMAIL_ADDRESS.matcher(state.correo.trim()).matches()){
            mostrarError("Ingresa un correo válido")
            return
        }
        if(state.telefono.length != 9 || !state.telefono.all { it.isDigit() }){
            mostrarError("El celular debe tener 9 dígitos")
            return
        }
        if(state.password.length < 6){
            mostrarError("La contraseña debe tener al menos 6 caracteres")
            return
        }
        if(state.password != state.confirmarPassword){
            mostrarError("Las contraseñas no coinciden")
            return
        }

        viewModelScope.launch {
            _registroState.update { it.copy(estaCargando = true) }
            registroUseCase(state.nombre.trim(), state.correo.trim().lowercase(), state.telefono, state.password)
                .onSuccess { usuario ->
                    sesionManager.guardarUsuario(usuario)
                    _registroState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar("Cuenta creada con éxito", SnackbarTipo.SUCCESS))
                    onSuccess()
                }
                .onFailure { error ->
                    _registroState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al registrar", SnackbarTipo.ERROR))
                }
        }
    }
}
