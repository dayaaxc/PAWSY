package com.example.pawsy.presentation.screens.registro

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val password: String = "",
    val confirmarPassword: String = "",
    val estaCargando: Boolean = false
)
