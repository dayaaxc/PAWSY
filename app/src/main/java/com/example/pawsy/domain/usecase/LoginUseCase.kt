package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Usuario
import com.example.pawsy.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(correo: String, password: String): Result<Usuario> = repository.login(correo, password)
}
