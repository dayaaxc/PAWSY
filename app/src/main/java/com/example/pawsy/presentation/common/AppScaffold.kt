package com.example.pawsy.presentation.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.presentation.event.UiEvent
import com.example.pawsy.presentation.event.UiEventBus
import com.example.pawsy.presentation.navigation.RutasNav
import com.example.pawsy.ui.theme.PawsyFondo
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppScaffold(
    navHostController: NavHostController,
    eventBus: UiEventBus,
    sesionManager: SesionManager,
    content : @Composable (PaddingValues) -> Unit
){
    val snackbarHostState = remember{ SnackbarHostState() }
    var snackbarTipo by remember { mutableStateOf(SnackbarTipo.DEFAULT) }

    val navBackStackEntry by navHostController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route
    val mostrarBarras = !RutasNav.esPantallaSinBarras(rutaActual)

    LaunchedEffect(Unit) {
        eventBus.eventos.collectLatest { evento->
            when(evento){
                is UiEvent.MostrarSnackbar -> {
                    snackbarTipo = evento.tipo
                    snackbarHostState.showSnackbar(evento.mensaje)
                }
            }
        }
    }

    Scaffold(
        containerColor = PawsyFondo,
        snackbarHost = { SnackbarCustom(hostState = snackbarHostState, tipo = snackbarTipo) },
        topBar = { if (mostrarBarras) AppTopBar(navHostController, sesionManager) },
        bottomBar = { if (mostrarBarras) AppBottomBar(navHostController) }
    ) {paddingValues ->
        content(paddingValues)
    }
}
