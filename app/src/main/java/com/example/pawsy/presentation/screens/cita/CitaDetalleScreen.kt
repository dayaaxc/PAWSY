package com.example.pawsy.presentation.screens.cita

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.pawsy.presentation.common.CargandoScreen
import com.example.pawsy.presentation.common.EstadoCitaBadge
import com.example.pawsy.presentation.common.InfoCard
import com.example.pawsy.presentation.common.QrImage
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyGrisClaro
import com.example.pawsy.ui.theme.PawsyRojo
import com.example.pawsy.ui.theme.PawsyRojoClaro
import com.example.pawsy.ui.theme.PawsyVerde
import com.example.pawsy.ui.theme.PawsyVerdeClaro
import com.example.pawsy.util.FechaUtil

@Composable
fun CitaDetalleScreen(
    onCalificar: (String) -> Unit,
    onIrAInicio: () -> Unit,
    viewModel: CitaDetalleViewModel = hiltViewModel()
) {
    val state by viewModel.detalleState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarCita()
    }

    if (state.estaCargando) {
        CargandoScreen()
        return
    }

    val cita = state.cita ?: return

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Tarjeta con el QR
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    EstadoCitaBadge(cita.estado)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("#${cita.codigo}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PawsyAzul)
                }
                Spacer(modifier = Modifier.height(12.dp))

                when (cita.estado) {
                    "PROGRAMADA" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth().background(PawsyCeleste, RoundedCornerShape(14.dp)).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PawsyAzul)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("¡Cita confirmada con éxito!", fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
                                Text("Tu cupo preferente ha sido reservado", fontSize = 12.sp, color = PawsyGris)
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier.background(Color.White, RoundedCornerShape(16.dp))
                                .padding(8.dp)
                        ) {
                            QrImage(
                                texto = "PAWSY|${cita.codigo}|${cita.id}|${cita.mascotaNombre}|${cita.fecha} ${cita.hora}",
                                tamanio = 210.dp
                            )
                        }
                        Text(
                            "Muestra este código QR en recepción para registrar tu ingreso preferente sin filas.",
                            fontSize = 12.sp,
                            color = PawsyGris,
                            textAlign = TextAlign.Center
                        )
                    }
                    "ATENDIDA" -> {
                        Text("✅", fontSize = 50.sp)
                        Text("Ingreso registrado", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PawsyVerde)
                        Text("La cita fue atendida en la clínica.", fontSize = 13.sp, color = PawsyGris)
                    }
                    else -> {
                        Text("❌", fontSize = 50.sp)
                        Text("Cita cancelada", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PawsyRojo)
                    }
                }
            }
        }

        // 2. Detalle del tratamiento
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, PawsyGrisClaro),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("DETALLE DEL TRATAMIENTO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PawsyGris)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).background(PawsyCeleste, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MedicalServices, contentDescription = null, tint = PawsyAzul)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cita.servicio, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PawsyAzulOscuro)
                        Text("S/ %.2f".format(cita.precio), fontWeight = FontWeight.Bold, color = PawsyAzul)
                    }
                }
            }
        }

        // 3. Datos de la cita
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoCard(Icons.Outlined.CalendarMonth, "Fecha", FechaUtil.formatear(cita.fecha), Modifier.weight(1f))
            InfoCard(Icons.Outlined.Schedule, "Hora", cita.hora, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoCard(Icons.Outlined.Pets, "Paciente", cita.mascotaNombre, Modifier.weight(1f))
            InfoCard(Icons.Outlined.LocationOn, "Sede", cita.sede, Modifier.weight(1f))
        }
        if (cita.observacion.isNotBlank()) {
            InfoCard(Icons.AutoMirrored.Outlined.Notes, "Observaciones", cita.observacion, Modifier.fillMaxWidth())
        }

        // 4. Acciones según el estado
        if (cita.estado == "PROGRAMADA") {
            Button(
                onClick = { viewModel.registrarCheckIn() },
                colors = ButtonDefaults.buttonColors(containerColor = PawsyVerde),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simular check-in en recepción", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { viewModel.mostrarCancelar() },
                colors = ButtonDefaults.buttonColors(containerColor = PawsyRojoClaro, contentColor = PawsyRojo),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cancelar cita", fontWeight = FontWeight.Bold)
            }
        }

        if (cita.estado == "ATENDIDA" && !cita.calificada) {
            Button(
                onClick = { onCalificar(cita.id) },
                colors = ButtonDefaults.buttonColors(containerColor = PawsyAzul),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Calificar atención", fontWeight = FontWeight.Bold)
            }
        }
        if (cita.calificada) {
            Row(
                modifier = Modifier.fillMaxWidth().background(PawsyVerdeClaro, RoundedCornerShape(12.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = PawsyVerde)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ya calificaste esta atención. ¡Gracias!", color = PawsyVerde, fontWeight = FontWeight.SemiBold)
            }
        }

        OutlinedButton(
            onClick = onIrAInicio,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp)
        ) {
            Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ver en Inicio")
        }
    }

    if (state.mostrarConfirmacionCancelar) {
        AlertDialog(
            onDismissRequest = { viewModel.ocultarCancelar() },
            title = { Text("Cancelar cita") },
            text = { Text("¿Seguro que deseas cancelar la cita de ${cita.mascotaNombre}?") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmarCancelar() }) {
                    Text("Sí, cancelar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.ocultarCancelar() }) { Text("No") }
            }
        )
    }
}
