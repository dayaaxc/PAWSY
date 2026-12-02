package com.example.pawsy.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pawsy.domain.model.Cita
import com.example.pawsy.ui.theme.PawsyAmarillo
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyGrisClaro
import com.example.pawsy.util.FechaUtil

@Composable
fun CitaItem(cita: Cita, onClick: () -> Unit, onCalificar: (() -> Unit)? = null) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, PawsyGrisClaro)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Cuadro con el día y mes
                Column(
                    modifier = Modifier.background(PawsyCeleste, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(FechaUtil.nombreMes(cita.fecha), fontSize = 11.sp, color = PawsyAzul)
                    Text(FechaUtil.numeroDia(cita.fecha), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PawsyAzul)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    EstadoCitaBadge(cita.estado)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(cita.servicio, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PawsyAzulOscuro)
                    Text("Paciente: ${cita.mascotaNombre}", fontSize = 12.sp, color = PawsyGris)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, null, tint = PawsyGris, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${FechaUtil.formatear(cita.fecha)} - ${cita.hora}", fontSize = 12.sp, color = PawsyGris)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, null, tint = PawsyGris, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(cita.sede, fontSize = 12.sp, color = PawsyGris)
                }
            }

            if (cita.calificada) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = PawsyAmarillo, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Atención calificada. ¡Gracias!", fontSize = 12.sp, color = PawsyGris)
                }
            } else if (onCalificar != null && cita.estado == "ATENDIDA") {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onCalificar,
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PawsyAzul)
                ) {
                    Icon(Icons.Default.Star, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Calificar atención", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
