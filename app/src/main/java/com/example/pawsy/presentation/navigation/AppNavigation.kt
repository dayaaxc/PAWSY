package com.example.pawsy.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.pawsy.presentation.screens.agendar.AgendarScreen
import com.example.pawsy.presentation.screens.calificar.CalificarScreen
import com.example.pawsy.presentation.screens.cita.CitaDetalleScreen
import com.example.pawsy.presentation.screens.historial.HistorialScreen
import com.example.pawsy.presentation.screens.inicio.InicioScreen
import com.example.pawsy.presentation.screens.login.LoginScreen
import com.example.pawsy.presentation.screens.mascotaform.MascotaFormScreen
import com.example.pawsy.presentation.screens.mascotas.MascotasScreen
import com.example.pawsy.presentation.screens.registro.RegistroScreen
import com.example.pawsy.presentation.screens.tienda.TiendaScreen
import com.example.pawsy.presentation.screens.vacunaform.VacunaFormScreen

// Navega a una pestaña de la barra inferior sin duplicar pantallas
fun NavHostController.irATab(ruta: String) {
    this.navigate(ruta) {
        popUpTo(RutasNav.INICIO) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavigation(navHostController: NavHostController, rutaInicial: String){
    NavHost(
        navController = navHostController,
        startDestination = rutaInicial
    ){
        composable(RutasNav.LOGIN){
            LoginScreen(
                onLoginExitoso = {
                    navHostController.navigate(RutasNav.INICIO) {
                        popUpTo(RutasNav.LOGIN) { inclusive = true }
                    }
                },
                onIrARegistro = { navHostController.navigate(RutasNav.REGISTRO) }
            )
        }

        composable(RutasNav.REGISTRO){
            RegistroScreen(
                onRegistroExitoso = {
                    navHostController.navigate(RutasNav.INICIO) {
                        popUpTo(RutasNav.LOGIN) { inclusive = true }
                    }
                },
                onVolver = { navHostController.popBackStack() }
            )
        }

        composable(RutasNav.INICIO){
            InicioScreen(
                onAgendar = { navHostController.irATab(RutasNav.AGENDAR) },
                onTienda = { navHostController.irATab(RutasNav.TIENDA) },
                onMascotas = { navHostController.irATab(RutasNav.MASCOTAS) },
                onCitaClick = { id -> navHostController.navigate(RutasNav.citaDetalle(id)) }
            )
        }

        composable(RutasNav.MASCOTAS){
            MascotasScreen(
                onAgregarMascota = { navHostController.navigate(RutasNav.mascotaForm()) },
                onEditarMascota = { id -> navHostController.navigate(RutasNav.mascotaForm(id)) },
                onRegistrarVacuna = { mascotaId -> navHostController.navigate(RutasNav.vacunaForm(mascotaId)) }
            )
        }

        composable(
            route = RutasNav.MASCOTA_FORM,
            arguments = listOf(navArgument("id"){
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ){
            MascotaFormScreen(onSuccess = { navHostController.popBackStack() })
        }

        composable(
            route = RutasNav.VACUNA_FORM,
            arguments = listOf(navArgument("mascotaId") { type = NavType.StringType })
        ){
            VacunaFormScreen(onSuccess = { navHostController.popBackStack() })
        }

        composable(RutasNav.AGENDAR){
            AgendarScreen(
                onCitaCreada = { id ->
                    navHostController.navigate(RutasNav.citaDetalle(id)) {
                        popUpTo(RutasNav.AGENDAR) { inclusive = true }
                    }
                },
                onAgregarMascota = { navHostController.navigate(RutasNav.mascotaForm()) }
            )
        }

        composable(
            route = RutasNav.CITA_DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ){
            CitaDetalleScreen(
                onCalificar = { id -> navHostController.navigate(RutasNav.calificar(id)) },
                onIrAInicio = { navHostController.irATab(RutasNav.INICIO) }
            )
        }

        composable(RutasNav.TIENDA){
            TiendaScreen()
        }

        composable(RutasNav.HISTORIAL){
            HistorialScreen(
                onCitaClick = { id -> navHostController.navigate(RutasNav.citaDetalle(id)) },
                onCalificar = { id -> navHostController.navigate(RutasNav.calificar(id)) }
            )
        }

        composable(
            route = RutasNav.CALIFICAR,
            arguments = listOf(navArgument("citaId") { type = NavType.StringType })
        ){
            CalificarScreen(onSuccess = { navHostController.popBackStack() })
        }
    }
}
