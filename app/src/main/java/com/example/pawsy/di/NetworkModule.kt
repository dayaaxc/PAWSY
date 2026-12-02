package com.example.pawsy.di

import com.example.pawsy.data.local.LocalStorage
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.data.remote.api.AuthApiService
import com.example.pawsy.data.remote.api.CitaApiService
import com.example.pawsy.data.remote.api.MascotaApiService
import com.example.pawsy.data.remote.api.ProductoApiService
import com.example.pawsy.data.repository.AuthRepositoryImpl
import com.example.pawsy.data.repository.CalificacionRepositoryImpl
import com.example.pawsy.data.repository.CitaRepositoryImpl
import com.example.pawsy.data.repository.MascotaRepositoryImpl
import com.example.pawsy.data.repository.ProductoRepositoryImpl
import com.example.pawsy.data.repository.ServicioRepositoryImpl
import com.example.pawsy.data.repository.VacunaRepositoryImpl
import com.example.pawsy.domain.repository.AuthRepository
import com.example.pawsy.domain.repository.CalificacionRepository
import com.example.pawsy.domain.repository.CitaRepository
import com.example.pawsy.domain.repository.MascotaRepository
import com.example.pawsy.domain.repository.ProductoRepository
import com.example.pawsy.domain.repository.ServicioRepository
import com.example.pawsy.domain.repository.VacunaRepository
import com.example.pawsy.util.Constantes
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // URL de la REST API "PawsyApi" en API Gateway, con el stage v1 (debe terminar en "/")
    private const val PAWSY_BASE_URL = "https://k2d5if0jj9.execute-api.us-east-1.amazonaws.com/v1/"

    // Un solo OkHttpClient compartido por los dos Retrofit
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder().addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }).build()
    }

    // --- Retrofit 1: AWS Cuenta 1 (auth y mascotas) — sin cambios ---
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(PAWSY_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // --- Retrofit 2: AWS Cuenta 2 (citas, historial y tienda) ---
    // El @Named evita el conflicto con el Retrofit de arriba: Hilt los trata como dos bindings distintos
    @Provides
    @Singleton
    @Named("RetrofitExtras")
    fun provideRetrofitExtras(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constantes.BASE_URL_EXTRAS)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // --- ApiServices Cuenta 1 ---
    @Provides
    @Singleton
    fun provideMascotaApiService(retrofit: Retrofit): MascotaApiService {
        return retrofit.create(MascotaApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    // --- ApiServices Cuenta 2 ---
    @Provides
    @Singleton
    fun provideCitaApiService(@Named("RetrofitExtras") retrofit: Retrofit): CitaApiService {
        return retrofit.create(CitaApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideProductoApiService(@Named("RetrofitExtras") retrofit: Retrofit): ProductoApiService {
        return retrofit.create(ProductoApiService::class.java)
    }

    // --- Repositorios en AWS Cuenta 1 ---
    @Provides
    @Singleton
    fun provideAuthRepository(api: AuthApiService): AuthRepository = AuthRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideMascotaRepository(api: MascotaApiService): MascotaRepository = MascotaRepositoryImpl(api)

    // --- Repositorios en AWS Cuenta 2 ---
    @Provides
    @Singleton
    fun provideCitaRepository(
        api: CitaApiService,
        servicioRepository: ServicioRepository,
        sesionManager: SesionManager,
        storage: LocalStorage
    ): CitaRepository = CitaRepositoryImpl(api, servicioRepository, sesionManager, storage)

    @Provides
    @Singleton
    fun provideProductoRepository(api: ProductoApiService): ProductoRepository = ProductoRepositoryImpl(api)

    // --- Repositorios locales (se guardan en el celular) ---
    @Provides
    @Singleton
    fun provideVacunaRepository(storage: LocalStorage): VacunaRepository = VacunaRepositoryImpl(storage)

    @Provides
    @Singleton
    fun provideServicioRepository(): ServicioRepository = ServicioRepositoryImpl()

    @Provides
    @Singleton
    fun provideCalificacionRepository(storage: LocalStorage): CalificacionRepository = CalificacionRepositoryImpl(storage)
}
