package com.example.pawsy.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(val ruta: String, val titulo: String, val icono: ImageVector) {
    object Inicio : BottomNavItem(RutasNav.INICIO, "Inicio", Icons.Default.Home)
    object Mascotas : BottomNavItem(RutasNav.MASCOTAS, "Mascotas", Icons.Default.Pets)
    object Agendar : BottomNavItem(RutasNav.AGENDAR, "Agendar", Icons.Default.CalendarMonth)
    object Tienda : BottomNavItem(RutasNav.TIENDA, "Tienda", Icons.Default.ShoppingBag)
    object Historial : BottomNavItem(RutasNav.HISTORIAL, "Historial", Icons.Default.History)
}
