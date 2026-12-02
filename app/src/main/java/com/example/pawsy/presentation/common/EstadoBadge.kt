package com.example.pawsy.presentation.common

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyGrisClaro
import com.example.pawsy.ui.theme.PawsyNaranja
import com.example.pawsy.ui.theme.PawsyNaranjaClaro
import com.example.pawsy.ui.theme.PawsyRojo
import com.example.pawsy.ui.theme.PawsyRojoClaro
import com.example.pawsy.ui.theme.PawsyVerde
import com.example.pawsy.ui.theme.PawsyVerdeClaro

// Pequeña etiqueta de color (como MetaBadge del ejemplo)
@Composable
fun EstadoBadge(texto: String, colorTexto: Color, colorFondo: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = colorFondo
    ) {
        Text(
            text = texto,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = colorTexto,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

// Badge según el estado de una cita
@Composable
fun EstadoCitaBadge(estado: String) {
    when (estado) {
        "PROGRAMADA" -> EstadoBadge("Programada", PawsyAzul, PawsyCeleste)
        "ATENDIDA" -> EstadoBadge("Atendida", PawsyVerde, PawsyVerdeClaro)
        "CANCELADA" -> EstadoBadge("Cancelada", PawsyRojo, PawsyRojoClaro)
        else -> EstadoBadge(estado, PawsyGris, PawsyGrisClaro)
    }
}

// Badge según cuántos días faltan para la próxima dosis
@Composable
fun EstadoDosisBadge(diasRestantes: Int?) {
    when {
        diasRestantes == null -> EstadoBadge("Completado", PawsyVerde, PawsyVerdeClaro)
        diasRestantes < 0 -> EstadoBadge("Vencida", PawsyRojo, PawsyRojoClaro)
        diasRestantes <= 15 -> EstadoBadge("Próxima dosis en $diasRestantes días", PawsyNaranja, PawsyNaranjaClaro)
        else -> EstadoBadge("Al día", PawsyVerde, PawsyVerdeClaro)
    }
}
