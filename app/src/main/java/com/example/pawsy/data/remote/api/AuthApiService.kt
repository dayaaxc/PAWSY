package com.example.pawsy.data.remote.api

import com.example.pawsy.data.remote.dto.ApiResponseDto
import com.example.pawsy.data.remote.dto.LoginDto
import com.example.pawsy.data.remote.dto.RegistroDto
import com.example.pawsy.data.remote.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body login: LoginDto): ApiResponseDto<UsuarioDto>

    @POST("auth/registro")
    suspend fun registro(@Body registro: RegistroDto): ApiResponseDto<UsuarioDto>
}
