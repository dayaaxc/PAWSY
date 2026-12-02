package com.example.pawsy.data.remote

import org.json.JSONObject
import retrofit2.HttpException

// Ejecuta la llamada a la API y, si el servidor responde con error (400, 401, 409...),
// lanza una excepción con el "message" que envía la Lambda para mostrarlo en el Snackbar.
suspend fun <T> llamadaSegura(bloque: suspend () -> T): T {
    try {
        return bloque()
    } catch (e: HttpException) {
        val cuerpo = e.response()?.errorBody()?.string()
        val mensaje = try {
            JSONObject(cuerpo ?: "").optString("message")
        } catch (ex: Exception) {
            ""
        }
        throw Exception(if (mensaje.isNotBlank()) mensaje else "Error del servidor (${e.code()})")
    }
}
