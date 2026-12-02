package com.example.pawsy.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

// "Base de datos" local del celular: guarda listas en SharedPreferences como JSON.
// Se usa para todo lo que NO está en AWS (vacunas, citas, reservas, calificaciones, stock).
@Singleton
class LocalStorage @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("pawsy_datos", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun <T> leerLista(clave: String, clase: Class<T>): MutableList<T> {
        val json = prefs.getString(clave, null) ?: return mutableListOf()
        val tipo = TypeToken.getParameterized(List::class.java, clase).type
        val lista: List<T> = gson.fromJson(json, tipo)
        return lista.toMutableList()
    }

    fun <T> guardarLista(clave: String, lista: List<T>) {
        prefs.edit().putString(clave, gson.toJson(lista)).apply()
    }

    fun leerEntero(clave: String, defecto: Int): Int = prefs.getInt(clave, defecto)

    fun guardarEntero(clave: String, valor: Int) {
        prefs.edit().putInt(clave, valor).apply()
    }
}
