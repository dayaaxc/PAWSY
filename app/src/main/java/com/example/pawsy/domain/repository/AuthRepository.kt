package com.example.pawsy.domain.repository

import com.example.pawsy.domain.model.Usuario

interface AuthRepository {
    suspend fun login(correo: String, password: String): Result<Usuario>
    suspend fun registro(nombre: String, correo: String, telefono: String, password: String): Result<Usuario>
}
