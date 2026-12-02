package com.example.pawsy.data.repository

import com.example.pawsy.data.local.DatosLocales
import com.example.pawsy.domain.model.Servicio
import com.example.pawsy.domain.repository.ServicioRepository
import javax.inject.Inject

class ServicioRepositoryImpl @Inject constructor() : ServicioRepository {

    override suspend fun getServicios(): Result<List<Servicio>> = runCatching {
        DatosLocales.SERVICIOS
    }
}
