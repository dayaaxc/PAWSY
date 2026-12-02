package com.example.pawsy.data.remote.api

import com.example.pawsy.data.remote.dto.ApiResponseDto
import com.example.pawsy.data.remote.dto.ProductoDto
import com.example.pawsy.data.remote.dto.ReservaDto
import com.example.pawsy.data.remote.dto.ReservaInsertarDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Usa el Retrofit @Named("RetrofitExtras") (BASE_URL_EXTRAS)
interface ProductoApiService {
    @GET("tienda")
    suspend fun getProductos(): ApiResponseDto<List<ProductoDto>>

    @POST("tienda")
    suspend fun reservar(@Body reserva: ReservaInsertarDto): ApiResponseDto<ReservaDto>
}
