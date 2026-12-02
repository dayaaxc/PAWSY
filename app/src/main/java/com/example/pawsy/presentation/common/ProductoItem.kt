package com.example.pawsy.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.EventAvailable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pawsy.domain.model.Producto
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyCeleste
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyRojo
import com.example.pawsy.ui.theme.PawsyRojoClaro
import com.example.pawsy.ui.theme.PawsyVerde
import com.example.pawsy.ui.theme.PawsyVerdeClaro

@Composable
fun ProductoItem(producto: Producto, onAgregar: () -> Unit) {
    val emoji = when {
        producto.categoria.contains("Alimento", ignoreCase = true) -> "🦴"
        producto.categoria.contains("Farmacia", ignoreCase = true) -> "💊"
        producto.categoria.contains("Juguete", ignoreCase = true) -> "🧸"
        producto.categoria.contains("Higiene", ignoreCase = true) -> "🧴"
        producto.categoria.contains("Accesorio", ignoreCase = true) -> "🎀"
        else -> "🐾"
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            if (producto.recetaRequerida) {
                EstadoBadge("Receta requerida", PawsyRojo, PawsyRojoClaro)
            } else {
                EstadoBadge("Disponible: ${producto.stock}", PawsyVerde, PawsyVerdeClaro)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier.fillMaxWidth().height(80.dp).background(PawsyCeleste, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 38.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(producto.categoria.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PawsyVerde)
            Text(
                producto.nombre,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = PawsyAzulOscuro,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                producto.descripcion,
                fontSize = 11.sp,
                color = PawsyGris,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text("S/ %.2f".format(producto.precio), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onAgregar,
                enabled = producto.stock > 0,
                modifier = Modifier.fillMaxWidth().height(36.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (producto.recetaRequerida) PawsyCeleste else PawsyAzul,
                    contentColor = if (producto.recetaRequerida) PawsyAzul else Color.White
                )
            ) {
                Icon(
                    imageVector = if (producto.recetaRequerida) Icons.Default.EventAvailable else Icons.Default.AddShoppingCart,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (producto.recetaRequerida) "Reservar" else "Añadir", fontSize = 12.sp)
            }
        }
    }
}
