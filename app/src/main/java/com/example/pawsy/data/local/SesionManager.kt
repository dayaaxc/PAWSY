package com.example.pawsy.data.local

import android.content.Context
import com.example.pawsy.domain.model.Usuario
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

// Guarda el usuario logueado en SharedPreferences para no pedir login cada vez
@Singleton
class SesionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("pawsy_sesion", Context.MODE_PRIVATE)

    fun guardarUsuario(usuario: Usuario) {
        prefs.edit()
            .putString("id", usuario.id)
            .putString("nombre", usuario.nombre)
            .putString("correo", usuario.correo)
            .putString("telefono", usuario.telefono)
            .apply()
    }

    fun estaLogueado(): Boolean = !prefs.getString("id", null).isNullOrEmpty()

    fun usuarioId(): String = prefs.getString("id", "") ?: ""

    fun nombre(): String = prefs.getString("nombre", "") ?: ""

    fun correo(): String = prefs.getString("correo", "") ?: ""

    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }
}
