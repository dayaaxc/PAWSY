package com.example.pawsy.domain.usecase

import com.example.pawsy.domain.model.Mascota
import com.example.pawsy.domain.repository.MascotaRepository
import javax.inject.Inject

class InsertarMascotaUseCase @Inject constructor(private val repository: MascotaRepository) {
    suspend operator fun invoke(mascota: Mascota): Result<Unit> = repository.insertarMascota(mascota)
}
