package com.example.pawsy.presentation.screens.calificar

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.pawsy.ui.theme.PawsyAmarillo
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyGrisClaro
import com.example.pawsy.ui.theme.PawsyNaranja
import com.example.pawsy.ui.theme.PawsyNaranjaClaro
import com.example.pawsy.util.FechaUtil

private val OPCIONES_DESTACADAS = listOf(
    "Atención cariñosa ✨",
    "Poco tiempo de espera ⚡",
    "Explicación clara 🩺",
    "Instalaciones limpias 🧼"
)

@Composable
fun CalificarScreen(onSuccess: () -> Unit, viewModel: CalificarViewModel = hiltViewModel()) {
    val state by viewModel.calificarState.collectAsState()

    if (state.estaCargando) {
        CargandoScreen()
        return
    }

    val cita = state.cita

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier.size(90.dp).background(PawsyCeleste, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Pets, contentDescription = null, tint = PawsyAzul, modifier = Modifier.size(48.dp))
        }

        Text(
            "¿Cómo fue la atención de ${cita?.mascotaNombre ?: "tu mascota"}?",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = PawsyAzulOscuro,
            textAlign = TextAlign.Center
        )
        if (cita != null) {
            Text(
                "${cita.servicio} • ${FechaUtil.formatear(cita.fecha)} ${cita.hora} • ${cita.sede}",
                fontSize = 13.sp,
                color = PawsyGris,
                textAlign = TextAlign.Center
            )
        }

        // Estrellas de 1 a 5 (HU06)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PawsyNaranjaClaro.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 1..5) {
                        Icon(
                            imageVector = if (i <= state.estrellas) Icons.Default.Star else Icons.Outlined.StarOutline,
                            contentDescription = "$i estrellas",
                            tint = if (i <= state.estrellas) PawsyAmarillo else PawsyNaranja,
                            modifier = Modifier.size(46.dp).clickable { viewModel.onEstrellasChange(i) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (state.estrellas) {
                        1 -> "Muy mala experiencia"
                        2 -> "Mala experiencia"
                        3 -> "Experiencia regular"
                        4 -> "Buena experiencia"
                        5 -> "¡Excelente experiencia!"
                        else -> "Toca una estrella para calificar"
                    },
                    color = PawsyNaranja,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            "¿Qué fue lo más destacable?",
            modifier = Modifier.fillMaxWidth(),
            fontWeight = FontWeight.SemiBold,
            color = PawsyAzulOscuro
        )
        // Opciones en filas de 2
        OPCIONES_DESTACADAS.chunked(2).forEach { fila ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                fila.forEach { opcion ->
                    FilterChip(
                        selected = state.destacados.contains(opcion),
                        onClick = { viewModel.onDestacadoClick(opcion) },
                        label = { Text(opcion, fontSize = 12.sp) },
                        border = BorderStroke(1.dp, PawsyGrisClaro),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PawsyAzul,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        OutlinedTextField(
            value = state.comentario,
            onValueChange = viewModel::onComentarioChange,
            label = { Text("Deja un comentario (opcional)") },
            minLines = 3,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.enviar(onSuccess) },
            colors = ButtonDefaults.buttonColors(containerColor = PawsyAzul),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Enviar calificación", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
