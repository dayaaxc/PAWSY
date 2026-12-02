package com.example.pawsy.data.remote.dto

import com.example.pawsy.domain.model.Usuario

data class UsuarioDto(
    val id: String?,
    val nombre: String?,
    val correo: String?,
    val telefono: String?
){
    fun toDomain(): Usuario {
        return Usuario(
            id = id.orEmpty(),
            nombre = nombre.orEmpty(),
            correo = correo.orEmpty(),
            telefono = telefono.orEmpty()
        )
    }
}
