package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Usuario
import com.example.pawsy.domain.repository.AuthRepository
import javax.inject.Inject

class RegistroUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(nombre: String, correo: String, telefono: String, password: String): Result<Usuario> =
        repository.registro(nombre, correo, telefono, password)
}
