package com.example.pawsy.presentation.screens.inicio

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.pawsy.presentation.common.CargandoScreen
import com.example.pawsy.presentation.common.CitaItem
import com.example.pawsy.presentation.common.EstadoDosisBadge
import com.example.pawsy.presentation.common.MascotaAvatar
import com.example.pawsy.presentation.common.SeccionTitulo
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyGrisClaro
import com.example.pawsy.ui.theme.PawsyNaranja
import com.example.pawsy.ui.theme.PawsyRojo
import com.example.pawsy.ui.theme.PawsyRojoClaro
import com.example.pawsy.util.Constantes
import com.example.pawsy.util.FechaUtil

@Composable
fun InicioScreen(
    onAgendar: () -> Unit,
    onTienda: () -> Unit,
    onMascotas: () -> Unit,
    onCitaClick: (String) -> Unit,
    viewModel: InicioViewModel = hiltViewModel()
){
    val inicioStates by viewModel.inicioStates.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.cargarDatos()
    }

    if(inicioStates.estaCargando){
        CargandoScreen()
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Saludo
        Column {
            Text("Hola, ${inicioStates.nombreUsuario.substringBefore(" ")} 👋", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
            Text("¿Cómo están tus compañeros hoy?", fontSize = 14.sp, color = PawsyGris)
        }

        // 2. Botón de emergencia S.O.S (HU04)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PawsyRojoClaro),
            border = BorderStroke(1.dp, PawsyRojo.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).background(PawsyRojo, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Emergencia S.O.S", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = PawsyRojo)
                        Text("¿Accidente o intoxicación? Actúa rápido.", fontSize = 12.sp, color = PawsyAzulOscuro)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Constantes.TELEFONO_CLINICA}"))
                            try { context.startActivity(intent) } catch (e: Exception) {
                                Toast.makeText(context, "No se pudo abrir el marcador", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PawsyRojo),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Llamar", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val uri = "geo:${Constantes.LATITUD_CLINICA},${Constantes.LONGITUD_CLINICA}" +
                                    "?q=${Constantes.LATITUD_CLINICA},${Constantes.LONGITUD_CLINICA}(${Uri.encode(Constantes.NOMBRE_CLINICA)})"
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                            try { context.startActivity(intent) } catch (e: Exception) {
                                Toast.makeText(context, "No se encontró una app de mapas", Toast.LENGTH_SHORT).show()
                            }
                        },
                        border = BorderStroke(1.dp, PawsyRojo),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Directions, contentDescription = null, tint = PawsyRojo, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ver ruta", color = PawsyRojo, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(Constantes.DIRECCION_CLINICA, fontSize = 11.sp, color = PawsyGris)
            }
        }

        // 3. Accesos rápidos
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccesoRapido(Icons.Default.CalendarMonth, "Agendar cita", "Consultas, vacunas y baños", Modifier.weight(1f), onAgendar)
            AccesoRapido(Icons.Default.ShoppingBag, "Tienda", "Alimentos y accesorios", Modifier.weight(1f), onTienda)
        }

        // 4. Próxima cita
        SeccionTitulo("Próxima cita")
        val proxima = inicioStates.proximaCita
        if (proxima != null) {
            CitaItem(cita = proxima, onClick = { onCitaClick(proxima.id) })
        } else {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, PawsyGrisClaro),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "No tienes citas programadas. ¡Agenda una para tu mascota!",
                    fontSize = 13.sp, color = PawsyGris, modifier = Modifier.padding(16.dp)
                )
            }
        }

        // 5. Alertas sanitarias (HU03)
        if (inicioStates.alertas.isNotEmpty()) {
            SeccionTitulo("Alertas sanitarias", "Ver carnet", onMascotas)
            inicioStates.alertas.forEach { vacuna ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, PawsyNaranja.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = PawsyNaranja)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${vacuna.nombre} - ${vacuna.mascotaNombre}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PawsyAzulOscuro)
                            Text("Fecha: ${FechaUtil.formatear(vacuna.proximaDosis)}", fontSize = 12.sp, color = PawsyGris)
                        }
                        EstadoDosisBadge(FechaUtil.diasHasta(vacuna.proximaDosis))
                    }
                }
            }
        }

        // 6. Mis compañeros
        SeccionTitulo("Tus compañeros", "Ver todos", onMascotas)
        if (inicioStates.listaMascotas.isEmpty()) {
            Text("Aún no registras mascotas.", fontSize = 13.sp, color = PawsyGris)
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(inicioStates.listaMascotas, key = { it.id }) { mascota ->
                    Column(
                        modifier = Modifier.clickable { onMascotas() },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MascotaAvatar(especie = mascota.especie, tamanio = 60.dp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(mascota.nombre, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PawsyAzulOscuro)
                    }
                }
            }
        }
    }
}

@Composable
private fun AccesoRapido(icono: ImageVector, titulo: String, subtitulo: String, modifier: Modifier, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, PawsyGrisClaro),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier.size(38.dp).background(PawsyCeleste, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = PawsyAzul)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(titulo, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PawsyAzulOscuro)
            Text(subtitulo, fontSize = 11.sp, color = PawsyGris)
        }
    }
}
