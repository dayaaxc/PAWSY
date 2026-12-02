package com.example.pawsy.presentation.screens.login

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.domain.usecase.LoginUseCase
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
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val sesionManager: SesionManager,
    private val eventBus: UiEventBus
): ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState = _loginState.asStateFlow()

    fun onCorreoChange(value: String) = _loginState.update { it.copy(correo = value) }
    fun onPasswordChange(value: String) = _loginState.update { it.copy(password = value) }
    fun onMostrarPassword() = _loginState.update { it.copy(mostrarPassword = !it.mostrarPassword) }

    private fun mostrarError(mensaje: String) {
        viewModelScope.launch {
            eventBus.lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.ERROR))
        }
    }

    fun iniciarSesion(onSuccess: () -> Unit){
        val state = _loginState.value
        if(state.correo.isBlank() || state.password.isBlank()){
            mostrarError("Ingresa tu correo y contraseña")
            return
        }
        if(!Patterns.EMAIL_ADDRESS.matcher(state.correo.trim()).matches()){
            mostrarError("Ingresa un correo válido")
            return
        }
        if(state.password.length < 6){
            mostrarError("La contraseña debe tener al menos 6 caracteres")
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(estaCargando = true) }
            loginUseCase(state.correo.trim().lowercase(), state.password)
                .onSuccess { usuario ->
                    sesionManager.guardarUsuario(usuario)
                    _loginState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar("¡Bienvenido, ${usuario.nombre}!", SnackbarTipo.SUCCESS))
                    onSuccess()
                }
                .onFailure { error ->
                    _loginState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al iniciar sesión", SnackbarTipo.ERROR))
                }
        }
    }
}
