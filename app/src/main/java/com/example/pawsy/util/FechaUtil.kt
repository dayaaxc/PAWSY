package com.example.pawsy.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Las fechas se guardan en la BD como "yyyy-MM-dd" y se muestran como "dd/MM/yyyy"
object FechaUtil {
    private val formatoBd = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val formatoVista = SimpleDateFormat("dd/MM/yyyy", Locale.US)
    private val formatoDia = SimpleDateFormat("EEE", Locale("es", "ES"))
    private val formatoMes = SimpleDateFormat("MMM", Locale("es", "ES"))

    fun hoy(): String = formatoBd.format(Calendar.getInstance().time)

    fun formatear(fechaBd: String): String {
        return try {
            val fecha = formatoBd.parse(fechaBd)
            if (fecha != null) formatoVista.format(fecha) else fechaBd
        } catch (e: Exception) {
            fechaBd
        }
    }

    // Días que faltan desde hoy hasta la fecha (negativo si ya pasó)
    fun diasHasta(fechaBd: String): Int? {
        return try {
            val fecha = formatoBd.parse(fechaBd) ?: return null
            val hoy = formatoBd.parse(hoy()) ?: return null
            ((fecha.time - hoy.time) / (1000L * 60 * 60 * 24)).toInt()
        } catch (e: Exception) {
            null
        }
    }

    fun armarFecha(anio: Int, mes: Int, dia: Int): String {
        val calendar = Calendar.getInstance()
        calendar.set(anio, mes, dia)
        return formatoBd.format(calendar.time)
    }

    // Lista de los próximos días para elegir en Agendar Cita
    fun proximosDias(cantidad: Int): List<String> {
        val lista = mutableListOf<String>()
        val calendar = Calendar.getInstance()
        for (i in 0 until cantidad) {
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            lista.add(formatoBd.format(calendar.time))
        }
        return lista
    }

    fun nombreDia(fechaBd: String): String {
        return try {
            val fecha = formatoBd.parse(fechaBd)
            if (fecha != null) formatoDia.format(fecha).replace(".", "").replaceFirstChar { it.uppercase() } else ""
        } catch (e: Exception) { "" }
    }

    fun numeroDia(fechaBd: String): String = fechaBd.takeLast(2)

    fun nombreMes(fechaBd: String): String {
        return try {
            val fecha = formatoBd.parse(fechaBd)
            if (fecha != null) formatoMes.format(fecha).replace(".", "").replaceFirstChar { it.uppercase() } else ""
        } catch (e: Exception) { "" }
    }
}
