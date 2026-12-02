package com.example.pawsy.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pawsy.domain.model.Vacuna
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyGrisClaro
import com.example.pawsy.ui.theme.PawsyNaranja
import com.example.pawsy.ui.theme.PawsyNaranjaClaro
import com.example.pawsy.util.FechaUtil

@Composable
fun VacunaItem(vacuna: Vacuna, onEliminar: () -> Unit) {
    val esVacuna = vacuna.tipo == "Vacuna"
    val dias = if (vacuna.proximaDosis.isNotBlank()) FechaUtil.diasHasta(vacuna.proximaDosis) else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, PawsyGrisClaro)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier.size(40.dp).background(
                    if (esVacuna) PawsyCeleste else PawsyNaranjaClaro, RoundedCornerShape(10.dp)
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (esVacuna) Icons.Default.Vaccines else Icons.Default.MedicalServices,
                    contentDescription = null,
                    tint = if (esVacuna) PawsyAzul else PawsyNaranja,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                EstadoDosisBadge(dias)
                Spacer(modifier = Modifier.height(4.dp))
                Text(vacuna.nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PawsyAzulOscuro)
                Text("${vacuna.tipo} • ${vacuna.mascotaNombre}", fontSize = 12.sp, color = PawsyGris)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Aplicada: ${FechaUtil.formatear(vacuna.fechaAplicacion)}", fontSize = 12.sp, color = PawsyAzulOscuro)
                if (vacuna.proximaDosis.isNotBlank()) {
                    Text(
                        "Próxima dosis: ${FechaUtil.formatear(vacuna.proximaDosis)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PawsyAzul
                    )
                }
                if (vacuna.veterinario.isNotBlank()) {
                    Text("Veterinario: ${vacuna.veterinario}", fontSize = 11.sp, color = PawsyGris)
                }
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Eliminar", tint = PawsyGris)
            }
        }
    }
}
