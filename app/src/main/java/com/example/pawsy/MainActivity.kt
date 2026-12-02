package com.example.pawsy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.presentation.common.AppScaffold
import com.example.pawsy.presentation.event.UiEventBus
import com.example.pawsy.presentation.navigation.AppNavigation
import com.example.pawsy.presentation.navigation.RutasNav
import com.example.pawsy.ui.theme.PawsyTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var eventBus: UiEventBus

    @Inject
    lateinit var sesionManager: SesionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Si ya inició sesión antes, entra directo al Inicio
        val rutaInicial = if (sesionManager.estaLogueado()) RutasNav.INICIO else RutasNav.LOGIN

        setContent {
            PawsyTheme {
                val navHostController = rememberNavController()
                AppScaffold(navHostController, eventBus, sesionManager) { paddingValues ->
                    Box(modifier = Modifier.fillMaxSize().padding(paddingValues)){
                        AppNavigation(navHostController, rutaInicial)
                    }
                }
            }
        }
    }
}
