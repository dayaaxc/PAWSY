package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Mascota
import com.example.pawsy.domain.repository.MascotaRepository
import javax.inject.Inject

class ActualizarMascotaUseCase @Inject constructor(private val repository: MascotaRepository) {
    suspend operator fun invoke(id: String, mascota: Mascota): Result<Unit> = repository.actualizarMascota(id, mascota)
}
