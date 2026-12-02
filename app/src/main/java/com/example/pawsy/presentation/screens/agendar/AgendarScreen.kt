package com.example.pawsy.presentation.screens.agendar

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.pawsy.presentation.common.MascotaChip
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyGrisClaro
import com.example.pawsy.ui.theme.PawsyVerde
import com.example.pawsy.util.Constantes
import com.example.pawsy.util.FechaUtil

@Composable
fun AgendarScreen(
    onCitaCreada: (String) -> Unit,
    onAgregarMascota: () -> Unit,
    viewModel: AgendarViewModel = hiltViewModel()
) {
    val state by viewModel.agendarState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarDatos()
    }

    if (state.estaCargando) {
        CargandoScreen()
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Agendar Cita", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
        Text(Constantes.NOMBRE_CLINICA, fontSize = 13.sp, color = PawsyGris)

        // Indicador de pasos
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, PawsyGrisClaro),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                PasoIndicador("Mascota", state.mascotaSeleccionada?.nombre ?: "-", state.mascotaSeleccionada != null)
                PasoIndicador("Servicio", state.servicioSeleccionado?.nombre ?: "-", state.servicioSeleccionado != null)
                PasoIndicador(
                    "Fecha y hora",
                    if (state.fecha.isNotBlank() && state.hora.isNotBlank()) "${FechaUtil.formatear(state.fecha)} ${state.hora}" else "-",
                    state.fecha.isNotBlank() && state.hora.isNotBlank()
                )
            }
        }

        // Paso 1: Mascota
        TituloPaso("1. ¿Quién es el paciente?")
        if (state.listaMascotas.isEmpty()) {
            Button(
                onClick = onAgregarMascota,
                colors = ButtonDefaults.buttonColors(containerColor = PawsyCeleste, contentColor = PawsyAzul),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Primero registra una mascota")
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.listaMascotas, key = { it.id }) { mascota ->
                    MascotaChip(
                        mascota = mascota,
                        seleccionada = mascota.id == state.mascotaSeleccionada?.id,
                        onClick = { viewModel.onMascotaChange(mascota) }
                    )
                }
            }
        }

        // Paso 2: Servicio
        TituloPaso("2. Elige el servicio")
        state.listaServicios.forEach { servicio ->
            val seleccionado = servicio.id == state.servicioSeleccionado?.id
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = if (seleccionado) PawsyCeleste else Color.White),
                border = BorderStroke(if (seleccionado) 2.dp else 1.dp, if (seleccionado) PawsyAzul else PawsyGrisClaro),
                modifier = Modifier.fillMaxWidth().clickable { viewModel.onServicioChange(servicio) }
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(servicio.nombre, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
                        Text(servicio.descripcion, fontSize = 12.sp, color = PawsyGris)
                        Text("${servicio.duracion} min", fontSize = 11.sp, color = PawsyAzul, fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("S/ %.2f".format(servicio.precio), fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
                        if (seleccionado) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PawsyAzul)
                        }
                    }
                }
            }
        }

        // Paso 3: Fecha y hora
        TituloPaso("3. Horario de la cita")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.diasDisponibles) { dia ->
                val seleccionado = dia == state.fecha
                Column(
                    modifier = Modifier
                        .background(if (seleccionado) PawsyAzul else Color.White, RoundedCornerShape(14.dp))
                        .clickable { viewModel.onFechaChange(dia) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(FechaUtil.nombreDia(dia), fontSize = 11.sp, color = if (seleccionado) Color.White else PawsyGris)
                    Text(FechaUtil.numeroDia(dia), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (seleccionado) Color.White else PawsyAzulOscuro)
                    Text(FechaUtil.nombreMes(dia), fontSize = 10.sp, color = if (seleccionado) Color.White else PawsyGris)
                }
            }
        }

        Text("Bloques disponibles", fontSize = 13.sp, color = PawsyGris)
        // Horarios en filas de 4
        Constantes.HORARIOS.chunked(4).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                fila.forEach { hora ->
                    val seleccionado = hora == state.hora
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (seleccionado) PawsyAzul else Color.White,
                        border = BorderStroke(1.dp, if (seleccionado) PawsyAzul else PawsyGrisClaro),
                        modifier = Modifier.weight(1f).clickable { viewModel.onHoraChange(hora) }
                    ) {
                        Text(
                            hora,
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold,
                            color = if (seleccionado) Color.White else PawsyAzulOscuro
                        )
                    }
                }
            }
        }

        // Paso 4: Sede
        TituloPaso("4. Sede")
        Constantes.SEDES.forEach { sede ->
            val seleccionado = sede == state.sede
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(if (seleccionado) PawsyCeleste else Color.White, RoundedCornerShape(12.dp))
                    .clickable { viewModel.onSedeChange(sede) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = PawsyAzul)
                Spacer(modifier = Modifier.width(8.dp))
                Text(sede, modifier = Modifier.weight(1f), color = PawsyAzulOscuro, fontWeight = FontWeight.SemiBold)
                if (seleccionado) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PawsyAzul)
            }
        }

        OutlinedTextField(
            value = state.observacion,
            onValueChange = viewModel::onObservacionChange,
            label = { Text("Observaciones (opcional)") },
            placeholder = { Text("Ej: Tiene la pata lastimada") },
            minLines = 2,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.confirmarCita(onCitaCreada) },
            enabled = !state.estaGuardando,
            colors = ButtonDefaults.buttonColors(containerColor = PawsyAzul),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (state.estaGuardando) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Confirmar cita", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun TituloPaso(texto: String) {
    Text(texto, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
}

@Composable
private fun PasoIndicador(titulo: String, valor: String, completado: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(100.dp)) {
        Box(
            modifier = Modifier.size(30.dp).background(if (completado) PawsyVerde else PawsyGrisClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(titulo, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
        Text(valor, fontSize = 10.sp, color = PawsyGris, maxLines = 1)
    }
}
