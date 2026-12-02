package com.example.pawsy.data.remote.api

import com.example.pawsy.data.remote.dto.ApiResponseDto
import com.example.pawsy.data.remote.dto.ListaDataDto
import com.example.pawsy.data.remote.dto.MascotaDto
import com.example.pawsy.data.remote.dto.MascotaInsertarDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MascotaApiService {
    @GET("mascotas")
    suspend fun getMascotas(): ApiResponseDto<ListaDataDto<MascotaDto>>

    @GET("mascotas/{id}")
    suspend fun getMascotaById(@Path("id") id: String): ApiResponseDto<MascotaDto>

    @POST("mascotas")
    suspend fun insertarMascota(@Body mascota: MascotaInsertarDto): ApiResponseDto<MascotaDto>

    @PUT("mascotas/{id}")
    suspend fun actualizarMascota(@Path("id") id: String, @Body mascota: MascotaInsertarDto): ApiResponseDto<MascotaDto>

    @DELETE("mascotas/{id}")
    suspend fun eliminarMascota(@Path("id") id: String): Response<Unit>
}
