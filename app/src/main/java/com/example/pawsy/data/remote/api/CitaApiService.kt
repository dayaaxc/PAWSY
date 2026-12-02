package com.example.pawsy.data.remote.api

import com.example.pawsy.data.remote.dto.ApiResponseDto
import com.example.pawsy.data.remote.dto.CitaDto
import com.example.pawsy.data.remote.dto.CitaEstadoDto
import com.example.pawsy.data.remote.dto.CitaInsertarDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Usa el Retrofit @Named("RetrofitExtras") (BASE_URL_EXTRAS)
interface CitaApiService {
    @POST("agendar")
    suspend fun agendarCita(@Body cita: CitaInsertarDto): ApiResponseDto<CitaDto>

    // Citas activas (ni COMPLETADA ni CANCELADA)
    @GET("citas")
    suspend fun getCitas(@Query("usuarioId") usuarioId: String): ApiResponseDto<List<CitaDto>>

    @PUT("citas/{id}")
    suspend fun actualizarEstado(@Path("id") id: String, @Body estado: CitaEstadoDto): ApiResponseDto<CitaDto>

    // Citas COMPLETADA o CANCELADA
    @GET("historial")
    suspend fun getHistorial(@Query("usuarioId") usuarioId: String): ApiResponseDto<List<CitaDto>>
}
