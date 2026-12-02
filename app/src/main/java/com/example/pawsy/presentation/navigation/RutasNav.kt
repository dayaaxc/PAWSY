package com.example.pawsy.presentation.navigation

object RutasNav {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val INICIO = "inicio"
    const val MASCOTAS = "mascotas"
    const val MASCOTA_FORM = "mascota_form?id={id}"
    const val VACUNA_FORM = "vacuna_form/{mascotaId}"
    const val AGENDAR = "agendar"
    const val CITA_DETALLE = "cita/{id}"
    const val TIENDA = "tienda"
    const val HISTORIAL = "historial"
    const val CALIFICAR = "calificar/{citaId}"

    // Funciones para armar las rutas con parámetros
    fun mascotaForm(id: String? = null): String = if(id != null) "mascota_form?id=$id" else "mascota_form"
    fun vacunaForm(mascotaId: String): String = "vacuna_form/$mascotaId"
    fun citaDetalle(id: String): String = "cita/$id"
    fun calificar(citaId: String): String = "calificar/$citaId"

    fun getTitulo(ruta: String?): String{
        return when{
            ruta == INICIO -> "Inicio"
            ruta == MASCOTAS -> "Mis Mascotas"
            ruta?.startsWith("mascota_form") == true -> "Datos de la Mascota"
            ruta?.startsWith("vacuna_form") == true -> "Registro Sanitario"
            ruta == AGENDAR -> "Agendar Cita"
            ruta?.startsWith("cita/") == true -> "Detalle de Cita"
            ruta == TIENDA -> "Tienda"
            ruta == HISTORIAL -> "Historial"
            ruta?.startsWith("calificar") == true -> "Calificar Atención"
            else -> "Pawsy"
        }
    }

    // Pantallas que aparecen en la barra inferior (no muestran flecha de regreso)
    fun esPantallaPrincipal(ruta: String?): Boolean {
        return ruta == INICIO || ruta == MASCOTAS || ruta == AGENDAR || ruta == TIENDA || ruta == HISTORIAL
    }

    // Login y Registro no muestran barra superior ni inferior
    fun esPantallaSinBarras(ruta: String?): Boolean {
        return ruta == null || ruta == LOGIN || ruta == REGISTRO
    }
}
