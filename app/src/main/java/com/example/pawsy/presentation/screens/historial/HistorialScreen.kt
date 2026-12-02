package com.example.pawsy.presentation.screens.historial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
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
import com.example.pawsy.presentation.common.CitaItem
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyGris

@Composable
fun HistorialScreen(
    onCitaClick: (String) -> Unit,
    onCalificar: (String) -> Unit,
    viewModel: HistorialViewModel = hiltViewModel()
) {
    val state by viewModel.historialState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarCitas()
    }

    if (state.estaCargando) {
        CargandoScreen()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Historial de citas", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
                Text("Revisa tus atenciones y califica el servicio", fontSize = 13.sp, color = PawsyGris)
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Todas", "Programadas", "Atendidas", "Canceladas")) { opcion ->
                    FilterChip(
                        selected = state.filtro == opcion,
                        onClick = { viewModel.cambiarFiltro(opcion) },
                        label = { Text(opcion) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PawsyAzul,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (state.citasFiltradas.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📋", fontSize = 50.sp)
                    Text("No hay citas en esta sección", color = PawsyGris)
                }
            }
        }

        items(state.citasFiltradas, key = { it.id }) { cita ->
            CitaItem(
                cita = cita,
                onClick = { onCitaClick(cita.id) },
                onCalificar = { onCalificar(cita.id) }
            )
        }
    }
}
