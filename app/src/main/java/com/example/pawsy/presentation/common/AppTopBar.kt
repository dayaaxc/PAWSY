package com.example.pawsy.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.presentation.navigation.RutasNav
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyGrisClaro
import com.example.pawsy.ui.theme.PawsyRojo

@Composable
fun AppTopBar(navController: NavHostController, sesionManager: SesionManager){
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val ruta = navBackStackEntry?.destination?.route
    val titulo = RutasNav.getTitulo(ruta)
    val mostrarBotonBack = !RutasNav.esPantallaPrincipal(ruta)
    var menuAbierto by remember { mutableStateOf(false) }

    Column(modifier = Modifier.background(Color.White).statusBarsPadding()){
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, bottom = 8.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if(mostrarBotonBack){
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Regresar",
                        tint = PawsyAzulOscuro,
                        modifier = Modifier.size(26.dp))
                }
            }else{
                Box(
                    modifier = Modifier.size(38.dp).background(PawsyCeleste, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Pets,
                        contentDescription = "Logo",
                        tint = PawsyAzul,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = "Pawsy", color = PawsyAzul, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = titulo, color = PawsyGris, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Botón de perfil con opción de cerrar sesión
            Box {
                IconButton(onClick = { menuAbierto = true }) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Perfil",
                        tint = PawsyAzul,
                        modifier = Modifier.size(30.dp)
                    )
                }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(sesionManager.nombre(), fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
                        Text(sesionManager.correo(), fontSize = 12.sp, color = PawsyGris)
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Cerrar sesión", color = PawsyRojo) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = PawsyRojo) },
                        onClick = {
                            menuAbierto = false
                            sesionManager.cerrarSesion()
                            navController.navigate(RutasNav.LOGIN) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = PawsyGrisClaro)
    }
}
