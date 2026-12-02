package com.example.pawsy.domain.repository

import com.example.pawsy.domain.model.Servicio

interface ServicioRepository {
    suspend fun getServicios(): Result<List<Servicio>>
}
