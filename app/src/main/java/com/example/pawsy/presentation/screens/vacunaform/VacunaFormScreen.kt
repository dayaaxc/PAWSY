package com.example.pawsy.presentation.screens.vacunaform

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.pawsy.presentation.common.CargandoScreen
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.util.Constantes
import com.example.pawsy.util.FechaUtil
import java.util.Calendar

@Composable
fun VacunaFormScreen(onSuccess: () -> Unit, viewModel: VacunaFormViewModel = hiltViewModel()) {
    val state by viewModel.formState.collectAsState()

    if (state.estaCargando) {
        CargandoScreen()
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Nuevo registro sanitario", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
        Text("Paciente: ${state.mascotaNombre}", fontSize = 14.sp, color = PawsyGris)

        Text("Tipo de registro", fontWeight = FontWeight.SemiBold, color = PawsyAzulOscuro)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Constantes.TIPOS_REGISTRO.forEach { tipo ->
                FilterChip(
                    selected = state.tipo == tipo,
                    onClick = { viewModel.onTipoChange(tipo) },
                    label = { Text(tipo) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PawsyAzul,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        OutlinedTextField(
            value = state.nombre,
            onValueChange = viewModel::onNombreChange,
            label = { Text(if (state.tipo == "Vacuna") "Nombre de la vacuna *" else "Producto desparasitante *") },
            placeholder = { Text(if (state.tipo == "Vacuna") "Ej: Antirrábica, Séxtuple" else "Ej: Drontal Plus") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        CampoFecha(
            etiqueta = "Fecha de aplicación *",
            valor = state.fechaAplicacion,
            onFechaElegida = viewModel::onFechaAplicacionChange
        )

        CampoFecha(
            etiqueta = "Próxima dosis (para la alerta)",
            valor = state.proximaDosis,
            onFechaElegida = viewModel::onProximaDosisChange
        )

        OutlinedTextField(
            value = state.veterinario,
            onValueChange = viewModel::onVeterinarioChange,
            label = { Text("Veterinario responsable") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = state.observacion,
            onValueChange = viewModel::onObservacionChange,
            label = { Text("Observaciones / lote") },
            minLines = 3,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.guardar(onSuccess) },
            colors = ButtonDefaults.buttonColors(containerColor = PawsyAzul),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Guardar registro", fontWeight = FontWeight.Bold)
        }
    }
}

// Campo de texto que abre el DatePickerDialog clásico de Android
@Composable
fun CampoFecha(etiqueta: String, valor: String, onFechaElegida: (String) -> Unit) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = if (valor.isBlank()) "" else FechaUtil.formatear(valor),
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        // Capa transparente encima para detectar el clic
        Box(
            modifier = Modifier.matchParentSize().clickable {
                DatePickerDialog(
                    context,
                    { _, anio, mes, dia -> onFechaElegida(FechaUtil.armarFecha(anio, mes, dia)) },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            }
        )
    }
}
