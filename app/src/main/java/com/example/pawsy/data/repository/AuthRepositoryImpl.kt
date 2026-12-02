package com.example.pawsy.data.repository

import com.example.pawsy.data.remote.api.AuthApiService
import com.example.pawsy.data.remote.dto.LoginDto
import com.example.pawsy.data.remote.dto.RegistroDto
import com.example.pawsy.data.remote.llamadaSegura
import com.example.pawsy.domain.model.Usuario
import com.example.pawsy.domain.repository.AuthRepository
import javax.inject.Inject

// Login y registro contra AWS: POST /auth/login y POST /auth/registro (tabla Pawsy_Usuarios)
class AuthRepositoryImpl @Inject constructor(
    private val apiAuth: AuthApiService
) : AuthRepository {

    override suspend fun login(correo: String, password: String): Result<Usuario> = runCatching {
        val response = llamadaSegura { apiAuth.login(LoginDto(correo, password)) }
        if (response.success) {
            response.data.toDomain()
        } else {
            throw Exception(response.message ?: "Correo o contraseña incorrectos")
        }
    }

    override suspend fun registro(nombre: String, correo: String, telefono: String, password: String): Result<Usuario> = runCatching {
        val response = llamadaSegura { apiAuth.registro(RegistroDto(nombre, correo, telefono, password)) }
        if (response.success) {
            response.data.toDomain()
        } else {
            throw Exception(response.message ?: "No se pudo registrar")
        }
    }
}
