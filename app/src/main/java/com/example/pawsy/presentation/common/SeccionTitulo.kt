package com.example.pawsy.presentation.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro

@Composable
fun SeccionTitulo(titulo: String, textoAccion: String? = null, onAccion: () -> Unit = {}) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
        Spacer(modifier = Modifier.weight(1f))
        if (textoAccion != null) {
            Text(
                textoAccion,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawsyAzul,
                modifier = Modifier.clickable { onAccion() }
            )
        }
    }
}
