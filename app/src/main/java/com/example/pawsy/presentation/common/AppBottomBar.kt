package com.example.pawsy.presentation.common

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.pawsy.presentation.navigation.BottomNavItem
import com.example.pawsy.presentation.navigation.irATab
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris

@Composable
fun AppBottomBar(navHostController: NavHostController){
    val opciones = listOf(
        BottomNavItem.Inicio,
        BottomNavItem.Mascotas,
        BottomNavItem.Agendar,
        BottomNavItem.Tienda,
        BottomNavItem.Historial
    )

    NavigationBar(containerColor = Color.White) {
        val navBackStackEntry by navHostController.currentBackStackEntryAsState()
        val rutaActual = navBackStackEntry?.destination?.route

        opciones.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icono, item.titulo) },
                label = { Text(item.titulo, fontSize = 11.sp) },
                selected = rutaActual == item.ruta,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PawsyAzul,
                    selectedTextColor = PawsyAzul,
                    indicatorColor = PawsyCeleste,
                    unselectedIconColor = PawsyGris,
                    unselectedTextColor = PawsyGris
                ),
                onClick = { navHostController.irATab(item.ruta) }
            )
        }
    }
}
