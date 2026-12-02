package com.example.pawsy.presentation.screens.login

data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val mostrarPassword: Boolean = false,
    val estaCargando: Boolean = false
)
