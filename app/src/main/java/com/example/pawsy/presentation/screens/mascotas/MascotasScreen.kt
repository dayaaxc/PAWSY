package com.example.pawsy.presentation.screens.mascotas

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.pawsy.presentation.common.CargandoScreen
import com.example.pawsy.presentation.common.CuadroInfo
import com.example.pawsy.presentation.common.EstadoBadge
import com.example.pawsy.presentation.common.InfoCard
import com.example.pawsy.presentation.common.MascotaAvatar
import com.example.pawsy.presentation.common.MascotaChip
import com.example.pawsy.presentation.common.VacunaItem
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyGrisClaro
import com.example.pawsy.ui.theme.PawsyRojo
import com.example.pawsy.ui.theme.PawsyRojoClaro
import com.example.pawsy.ui.theme.PawsyVerde
import com.example.pawsy.ui.theme.PawsyVerdeClaro

@Composable
fun MascotasScreen(
    onAgregarMascota: () -> Unit,
    onEditarMascota: (String) -> Unit,
    onRegistrarVacuna: (String) -> Unit,
    viewModel: MascotasViewModel = hiltViewModel()
) {
    val state by viewModel.mascotasState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarDatos()
    }

    if (state.estaCargando) {
        CargandoScreen()
        return
    }

    // Sin mascotas registradas
    if (state.listaMascotas.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🐾", fontSize = 60.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Aún no registras mascotas", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
            Text("Crea su pasaporte sanitario digital", fontSize = 13.sp, color = PawsyGris)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAgregarMascota,
                colors = ButtonDefaults.buttonColors(containerColor = PawsyAzul),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Registrar mascota")
            }
        }
        return
    }

    val mascota = state.mascotaSeleccionada
    val vacunasMascota = state.listaVacunas
        .filter { it.mascotaId == mascota?.id }
        .filter {
            when (state.filtro) {
                "Vacunas" -> it.tipo == "Vacuna"
                "Desparasitación" -> it.tipo == "Desparasitación"
                else -> true
            }
        }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Tus compañeros
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Tus Compañeros", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
            Spacer(modifier = Modifier.weight(1f))
            CuadroInfo(Icons.Default.Pets, "${state.listaMascotas.size} REGISTRADOS")
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.listaMascotas, key = { it.id }) { item ->
                MascotaChip(
                    mascota = item,
                    seleccionada = item.id == mascota?.id,
                    onClick = { viewModel.seleccionarMascota(item) }
                )
            }
            item {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, PawsyAzul),
                    modifier = Modifier.clickable { onAgregarMascota() }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = PawsyAzul, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Añadir", color = PawsyAzul, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (mascota != null) {
            // 2. Pasaporte sanitario
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MascotaAvatar(especie = mascota.especie, tamanio = 52.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Pasaporte Sanitario", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PawsyAzulOscuro)
                                Spacer(modifier = Modifier.width(6.dp))
                                EstadoBadge("Activo", PawsyVerde, PawsyVerdeClaro)
                            }
                            Text("Documento oficial de registro veterinario", fontSize = 11.sp, color = PawsyGris)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(mascota.nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PawsyAzul)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoCard(Icons.Default.Cake, "Edad", mascota.edad, Modifier.weight(1f))
                        InfoCard(Icons.Default.MonitorWeight, "Peso actual", "${mascota.peso} kg", Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoCard(Icons.Default.Badge, "Raza / Especie", "${mascota.raza} (${mascota.especie})", Modifier.weight(1f))
                        InfoCard(Icons.Default.HealthAndSafety, "Esterilizado", if (mascota.esterilizado) "Sí" else "No", Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoCard(
                        Icons.Default.Memory,
                        "N° Microchip homologado",
                        mascota.microchip.ifBlank { "No registrado" },
                        Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onEditarMascota(mascota.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = PawsyCeleste, contentColor = PawsyAzul),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Editar", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.mostrarEliminar() },
                            colors = ButtonDefaults.buttonColors(containerColor = PawsyRojoClaro, contentColor = PawsyRojo),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Eliminar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 3. Trazabilidad sanitaria (HU03)
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(PawsyAzul, RoundedCornerShape(4.dp)))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Trazabilidad Sanitaria", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
                }
                Text("Historial de vacunas, dosis preventivas y desparasitaciones", fontSize = 12.sp, color = PawsyGris)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todo", "Vacunas", "Desparasitación").forEach { opcion ->
                    FilterChip(
                        selected = state.filtro == opcion,
                        onClick = { viewModel.cambiarFiltro(opcion) },
                        label = { Text(opcion, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PawsyAzul,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (vacunasMascota.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, PawsyGrisClaro),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No hay registros todavía para ${mascota.nombre}.",
                        fontSize = 13.sp, color = PawsyGris, modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                vacunasMascota.forEach { vacuna ->
                    VacunaItem(vacuna = vacuna, onEliminar = { viewModel.pedirEliminarVacuna(vacuna) })
                }
            }

            Button(
                onClick = { onRegistrarVacuna(mascota.id) },
                colors = ButtonDefaults.buttonColors(containerColor = PawsyAzul),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Default.Vaccines, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Registrar vacuna o desparasitación", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (state.mostrarConfirmacionEliminar && mascota != null) {
        AlertDialog(
            onDismissRequest = { viewModel.ocultarEliminar() },
            title = { Text("Eliminar mascota") },
            text = { Text("¿Seguro que deseas eliminar a ${mascota.nombre}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmarEliminarMascota() }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.ocultarEliminar() }) { Text("Cancelar") }
            }
        )
    }

    val vacunaAEliminar = state.vacunaAEliminar
    if (vacunaAEliminar != null) {
        AlertDialog(
            onDismissRequest = { viewModel.ocultarEliminarVacuna() },
            title = { Text("Eliminar registro") },
            text = { Text("¿Eliminar el registro \"${vacunaAEliminar.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmarEliminarVacuna() }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.ocultarEliminarVacuna() }) { Text("Cancelar") }
            }
        )
    }
}
