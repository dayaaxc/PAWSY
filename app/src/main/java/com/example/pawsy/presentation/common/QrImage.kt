package com.example.pawsy.presentation.common

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

// Genera un código QR a partir de un texto usando la librería ZXing (HU02)
@Composable
fun QrImage(texto: String, tamanio: Dp = 200.dp) {
    val bitmap = remember(texto) { generarQr(texto) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Código QR de la cita",
            modifier = Modifier.size(tamanio)
        )
    }
}

private fun generarQr(texto: String): Bitmap? {
    return try {
        val tamanio = 512
        val matriz = QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, tamanio, tamanio)
        val bitmap = Bitmap.createBitmap(tamanio, tamanio, Bitmap.Config.RGB_565)
        for (x in 0 until tamanio) {
            for (y in 0 until tamanio) {
                bitmap.setPixel(x, y, if (matriz.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        bitmap
    } catch (e: Exception) {
        null
    }
}
