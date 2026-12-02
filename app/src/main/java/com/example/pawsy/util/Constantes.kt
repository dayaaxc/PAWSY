package com.example.pawsy.util

object Constantes {
    // URL de la segunda API (HTTP API en API Gateway, Cuenta 2): citas, historial y tienda.
    // Debe terminar en "/" para que Retrofit concatene bien las rutas ("agendar", "citas", ...).
    const val BASE_URL_EXTRAS = "https://xk343hih4m.execute-api.us-east-1.amazonaws.com/"

    // Datos de la clínica para el botón S.O.S (HU04)
    const val TELEFONO_CLINICA = "016543210"
    const val NOMBRE_CLINICA = "Clínica Veterinaria Pawsy"
    const val DIRECCION_CLINICA = "Av. Arica 1150, Breña, Lima"
    const val LATITUD_CLINICA = "-12.0597"
    const val LONGITUD_CLINICA = "-77.0505"

    val ESPECIES = listOf("Perro", "Gato", "Conejo", "Ave", "Otro")
    val TIPOS_REGISTRO = listOf("Vacuna", "Desparasitación")
    val SEDES = listOf("Sede Breña", "Sede Miraflores", "Sede San Borja")
    val HORARIOS = listOf("09:00", "10:00", "11:00", "12:00", "15:00", "16:00", "17:00", "18:00")
}
