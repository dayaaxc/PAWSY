package com.example.pawsy.presentation.event

import com.example.pawsy.presentation.common.SnackbarTipo

interface UiEvent {
    data class MostrarSnackbar(val mensaje: String, val tipo: SnackbarTipo): UiEvent
}
