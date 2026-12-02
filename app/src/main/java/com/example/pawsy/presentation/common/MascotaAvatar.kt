package com.example.pawsy.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pawsy.domain.model.Mascota
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyGrisClaro

// Círculo con un emoji según la especie
@Composable
fun MascotaAvatar(especie: String, tamanio: Dp = 44.dp) {
    val emoji = when (especie) {
        "Perro" -> "🐶"
        "Gato" -> "🐱"
        "Conejo" -> "🐰"
        "Ave" -> "🐦"
        else -> "🐾"
    }
    Box(
        modifier = Modifier.size(tamanio).background(PawsyCeleste, CircleShape).border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = (tamanio.value / 2).sp)
    }
}

// Chip de la mascota para seleccionarla (Mis Mascotas y Agendar)
@Composable
fun MascotaChip(mascota: Mascota, seleccionada: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = if (seleccionada) PawsyAzul else Color.White,
        border = BorderStroke(1.dp, if (seleccionada) PawsyAzul else PawsyGrisClaro),
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MascotaAvatar(especie = mascota.especie, tamanio = 40.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = mascota.nombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (seleccionada) Color.White else PawsyAzulOscuro
                )
                Text(
                    text = mascota.raza,
                    fontSize = 11.sp,
                    color = if (seleccionada) Color.White.copy(alpha = 0.8f) else PawsyGris
                )
            }
        }
    }
}
