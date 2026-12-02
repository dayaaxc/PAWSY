package com.example.pawsy.util

// Estados de una cita (sin enum class: solo constantes String).
// La app trabaja con PROGRAMADA / ATENDIDA / CANCELADA y la API de AWS con
// PENDIENTE / COMPLETADA / CANCELADA, así que aquí se traduce entre ambos.
object EstadoCita {
    // Estados que usa la app (pantallas, filtros, badges)
    const val PROGRAMADA = "PROGRAMADA"
    const val ATENDIDA = "ATENDIDA"
    const val CANCELADA = "CANCELADA"

    // Estados que usa la Lambda en DynamoDB
    const val API_PENDIENTE = "PENDIENTE"
    const val API_COMPLETADA = "COMPLETADA"
    const val API_CANCELADA = "CANCELADA"

    // API -> App
    fun desdeApi(estadoApi: String?): String {
        return when (estadoApi?.uppercase()) {
            API_COMPLETADA -> ATENDIDA
            API_CANCELADA -> CANCELADA
            else -> PROGRAMADA
        }
    }

    // App -> API
    fun haciaApi(estadoApp: String): String {
        return when (estadoApp.uppercase()) {
            ATENDIDA, API_COMPLETADA -> API_COMPLETADA
            CANCELADA -> API_CANCELADA
            else -> API_PENDIENTE
        }
    }
}
