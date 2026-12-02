# Integración API Cuenta 2 (Citas, Historial, Tienda) — Pawsy_v3

Auth y Mascotas **no se tocaron** (mismo `PAWSY_BASE_URL`, mismo `Retrofit` sin nombre, mismos ApiServices y repos).

## 1. Configuración de la nueva URL

**`util/Constantes.kt`** → se añadió:
```kotlin
const val BASE_URL_EXTRAS = "https://xk343hih4m.execute-api.us-east-1.amazonaws.com/"
```
(sin stage porque es HTTP API con `$default`; termina en `/`).

**`di/NetworkModule.kt`** → segundo Retrofit calificado, reutilizando el mismo `OkHttpClient`:
```kotlin
@Provides @Singleton @Named("RetrofitExtras")
fun provideRetrofitExtras(okHttpClient: OkHttpClient): Retrofit =
    Retrofit.Builder().baseUrl(Constantes.BASE_URL_EXTRAS).client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create()).build()

@Provides @Singleton
fun provideCitaApiService(@Named("RetrofitExtras") retrofit: Retrofit): CitaApiService = ...
```
Hilt ve `Retrofit` (sin qualifier) y `@Named("RetrofitExtras") Retrofit` como **dos bindings distintos**, así que conviven sin conflicto. Las rutas en los ApiService van **sin `/` inicial** (`"agendar"`, `"citas/{id}"`) para no pisar la base URL.

## 2. Archivos

| Estado | Ruta (`app/src/main/java/com/example/pawsy/...`) |
|---|---|
| Modificado | `util/Constantes.kt` |
| Nuevo | `util/EstadoCita.kt` (traducción de estados, `object` + `const val`, sin enum) |
| Modificado | `di/NetworkModule.kt` |
| Nuevo | `data/remote/dto/CitaDto.kt` (+ `toDomain()`) |
| Nuevo | `data/remote/dto/CitaInsertarDto.kt` |
| Nuevo | `data/remote/dto/CitaEstadoDto.kt` |
| Nuevo | `data/remote/dto/ProductoDto.kt` (+ `toDomain()`) |
| Nuevo | `data/remote/dto/ReservaItemDto.kt` |
| Nuevo | `data/remote/dto/ReservaInsertarDto.kt` |
| Nuevo | `data/remote/dto/ReservaDto.kt` |
| Nuevo | `data/remote/api/CitaApiService.kt` |
| Nuevo | `data/remote/api/ProductoApiService.kt` |
| Modificado | `data/repository/CitaRepositoryImpl.kt` |
| Modificado | `data/repository/ProductoRepositoryImpl.kt` |

No se tocó ningún `.gradle.kts`, ViewModel, UseCase, pantalla ni modelo de dominio.

## 3. Revisión de compatibilidad

**Contratos:** `CitaRepositoryImpl` implementa exactamente `getCitas(usuarioId)`, `getCitaById(id)`, `insertarCita(cita)`, `actualizarEstado(cita, nuevoEstado)`; `ProductoRepositoryImpl` implementa `getProductos()` y `reservar(usuarioId, carrito)`. Las firmas no cambian, así que los UseCases siguen igual.

**Estados:** la app usa `PROGRAMADA / ATENDIDA / CANCELADA` y la Lambda `PENDIENTE / COMPLETADA / CANCELADA`. `EstadoCita` traduce en la capa data, por eso `EstadoBadge`, `HistorialUiState`, `CitaDetalleScreen` e `InicioViewModel` siguen funcionando sin cambios.

| Endpoint | Método del repo | Quién lo usa |
|---|---|---|
| `POST /agendar` | `insertarCita` | `AgendarViewModel` (ya manda `sesionManager.usuarioId()`) |
| `GET /citas` + `GET /historial` (en paralelo, unidas) | `getCitas` | `HistorialViewModel`, `InicioViewModel` |
| (no hay `GET /citas/{id}`) → busca en `getCitas(sesionManager.usuarioId())` | `getCitaById` | `CitaDetalleViewModel`, `CalificarViewModel` |
| `PUT /citas/{id}` `{"estado":"COMPLETADA"/"CANCELADA"}` | `actualizarEstado` | `CitaDetalleViewModel` (check-in y cancelar) |
| `GET /tienda` | `getProductos` | `TiendaViewModel` |
| `POST /tienda` `{usuarioId, items, total}` | `reservar` | `TiendaViewModel` (ya manda `sesionManager.usuarioId()`) |

**Datos que el modelo `Cita` tiene y la API no:**
- `servicioId`: el repo lo busca por nombre en `ServicioRepository`.
- `precio`, `sede`, `codigo`: se envían como campos extra en `POST /agendar`. Si la Lambda no los guarda, el precio sale del catálogo de servicios, el código se arma con el id (`PAWSY-XXXXX`) y la sede queda vacía.
- `calificada`: se calcula con las calificaciones guardadas en el celular (`CalificacionRepositoryImpl` sigue siendo local).
- `recetaRequerida` (Producto): queda en `false` si la tabla `PawsyProductos` no tiene ese campo.

**Pendiente fuera de esta tarea:** `presentation/common/SnackbarTipo.kt` ya era `enum class` antes; no se modificó.

## 4. Código completo

### `app/src/main/java/com/example/pawsy/util/Constantes.kt`
```kotlin
package com.example.pawsy.util

object Constantes {
    // URL de la segunda API (HTTP API en API Gateway, Cuenta 2): citas, historial y tienda.
    // Debe terminar en "/" para que Retrofit concatene bien las rutas ("agendar", "citas", ...).
    const val BASE_URL_EXTRAS = "https://xk343hih4m.execute-api.us-east-1.amazonaws.com/"

    // Datos de la clínica para el botón S.O.S (HU04)
    const val TELEFONO_CLINICA = "016543210"
    const val NOMBRE_CLINICA = "Clínica Veterinaria Pawsy"
    const val DIRECCION_CLINICA = "Av. Arica 1150, Breña, Lima"
    const val LATITUD_CLINICA = "-12.0597"
    const val LONGITUD_CLINICA = "-77.0505"

    val ESPECIES = listOf("Perro", "Gato", "Conejo", "Ave", "Otro")
    val TIPOS_REGISTRO = listOf("Vacuna", "Desparasitación")
    val SEDES = listOf("Sede Breña", "Sede Miraflores", "Sede San Borja")
    val HORARIOS = listOf("09:00", "10:00", "11:00", "12:00", "15:00", "16:00", "17:00", "18:00")
}
```

### `app/src/main/java/com/example/pawsy/util/EstadoCita.kt`
```kotlin
package com.example.pawsy.util

// Estados de una cita (sin enum class: solo constantes String).
// La app trabaja con PROGRAMADA / ATENDIDA / CANCELADA y la API de AWS con
// PENDIENTE / COMPLETADA / CANCELADA, así que aquí se traduce entre ambos.
object EstadoCita {
    // Estados que usa la app (pantallas, filtros, badges)
    const val PROGRAMADA = "PROGRAMADA"
    const val ATENDIDA = "ATENDIDA"
    const val CANCELADA = "CANCELADA"

    // Estados que usa la Lambda en DynamoDB
    const val API_PENDIENTE = "PENDIENTE"
    const val API_COMPLETADA = "COMPLETADA"
    const val API_CANCELADA = "CANCELADA"

    // API -> App
    fun desdeApi(estadoApi: String?): String {
        return when (estadoApi?.uppercase()) {
            API_COMPLETADA -> ATENDIDA
            API_CANCELADA -> CANCELADA
            else -> PROGRAMADA
        }
    }

    // App -> API
    fun haciaApi(estadoApp: String): String {
        return when (estadoApp.uppercase()) {
            ATENDIDA, API_COMPLETADA -> API_COMPLETADA
            CANCELADA -> API_CANCELADA
            else -> API_PENDIENTE
        }
    }
}
```

### `app/src/main/java/com/example/pawsy/di/NetworkModule.kt`
```kotlin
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
```

### `app/src/main/java/com/example/pawsy/data/remote/dto/CitaDto.kt`
```kotlin
package com.example.pawsy.data.remote.dto

import com.example.pawsy.domain.model.Cita
import com.example.pawsy.util.EstadoCita

// Cita tal como la devuelve la Lambda (POST /agendar, GET /citas, PUT /citas/{id}, GET /historial)
data class CitaDto(
    val id: String?,
    val usuarioId: String?,
    val mascotaId: String?,
    val mascotaNombre: String?,
    val servicioId: String?,
    val servicioNombre: String?,
    val fecha: String?,
    val hora: String?,
    val notas: String?,
    val estado: String?,
    // Campos extra que la app envía; si la Lambda no los guarda llegan en null
    val precio: Double?,
    val sede: String?,
    val codigo: String?
){
    fun toDomain(): Cita {
        val idCita = id.orEmpty()
        return Cita(
            id = idCita,
            usuarioId = usuarioId.orEmpty(),
            mascotaId = mascotaId.orEmpty(),
            mascotaNombre = mascotaNombre.orEmpty(),
            servicio = servicioNombre.orEmpty(),
            precio = precio ?: 0.0,
            fecha = fecha.orEmpty(),
            hora = hora.orEmpty(),
            sede = sede.orEmpty(),
            observacion = notas.orEmpty(),
            estado = EstadoCita.desdeApi(estado),
            // Si la API no guarda un código, se arma uno a partir del id para el QR
            codigo = if (!codigo.isNullOrBlank()) codigo else "PAWSY-" + idCita.take(5).uppercase(),
            calificada = false
        )
    }
}
```

### `app/src/main/java/com/example/pawsy/data/remote/dto/CitaInsertarDto.kt`
```kotlin
package com.example.pawsy.data.remote.dto

// Body de POST /agendar
data class CitaInsertarDto(
    val usuarioId: String,
    val mascotaId: String,
    val mascotaNombre: String,
    val servicioId: String,
    val servicioNombre: String,
    val fecha: String,
    val hora: String,
    val notas: String,
    // Extras para no perder datos que muestra la app (la Lambda puede ignorarlos)
    val precio: Double,
    val sede: String,
    val codigo: String
)
```

### `app/src/main/java/com/example/pawsy/data/remote/dto/CitaEstadoDto.kt`
```kotlin
package com.example.pawsy.data.remote.dto

// Body de PUT /citas/{id}: {"estado": "COMPLETADA"} o {"estado": "CANCELADA"}
data class CitaEstadoDto(
    val estado: String
)
```

### `app/src/main/java/com/example/pawsy/data/remote/dto/ProductoDto.kt`
```kotlin
package com.example.pawsy.data.remote.dto

import com.example.pawsy.domain.model.Producto

// Producto tal como lo devuelve GET /tienda
data class ProductoDto(
    val id: String?,
    val nombre: String?,
    val descripcion: String?,
    val precio: Double?,
    val stock: Int?,
    val categoria: String?,
    // Opcional: si la tabla PawsyProductos no lo tiene, llega en null
    val recetaRequerida: Boolean?
){
    fun toDomain(): Producto {
        return Producto(
            id = id.orEmpty(),
            nombre = nombre.orEmpty(),
            categoria = categoria.orEmpty(),
            descripcion = descripcion.orEmpty(),
            precio = precio ?: 0.0,
            stock = stock ?: 0,
            recetaRequerida = recetaRequerida ?: false
        )
    }
}
```

### `app/src/main/java/com/example/pawsy/data/remote/dto/ReservaItemDto.kt`
```kotlin
package com.example.pawsy.data.remote.dto

// Cada producto del carrito dentro de "items" en POST /tienda
data class ReservaItemDto(
    val productoId: String,
    val nombre: String,
    val cantidad: Int,
    val precioUnitario: Double,
    val subtotal: Double
)
```

### `app/src/main/java/com/example/pawsy/data/remote/dto/ReservaInsertarDto.kt`
```kotlin
package com.example.pawsy.data.remote.dto

// Body de POST /tienda
data class ReservaInsertarDto(
    val usuarioId: String,
    val items: List<ReservaItemDto>,
    val total: Double
)
```

### `app/src/main/java/com/example/pawsy/data/remote/dto/ReservaDto.kt`
```kotlin
package com.example.pawsy.data.remote.dto

// Reserva creada que devuelve POST /tienda en "data"
data class ReservaDto(
    val id: String?,
    val usuarioId: String?,
    val items: List<ReservaItemDto>?,
    val total: Double?,
    val estado: String?,
    val fecha: String?
)
```

### `app/src/main/java/com/example/pawsy/data/remote/api/CitaApiService.kt`
```kotlin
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
```

### `app/src/main/java/com/example/pawsy/data/remote/api/ProductoApiService.kt`
```kotlin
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
```

### `app/src/main/java/com/example/pawsy/data/repository/CitaRepositoryImpl.kt`
```kotlin
package com.example.pawsy.data.repository

import com.example.pawsy.data.local.LocalStorage
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.data.remote.api.CitaApiService
import com.example.pawsy.data.remote.dto.ApiResponseDto
import com.example.pawsy.data.remote.dto.CitaDto
import com.example.pawsy.data.remote.dto.CitaEstadoDto
import com.example.pawsy.data.remote.dto.CitaInsertarDto
import com.example.pawsy.data.remote.llamadaSegura
import com.example.pawsy.domain.model.Calificacion
import com.example.pawsy.domain.model.Cita
import com.example.pawsy.domain.repository.CitaRepository
import com.example.pawsy.domain.repository.ServicioRepository
import com.example.pawsy.util.EstadoCita
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import kotlin.random.Random

// Citas en AWS (Cuenta 2): /agendar, /citas, /citas/{id}, /historial
class CitaRepositoryImpl @Inject constructor(
    private val apiCita: CitaApiService,
    private val servicioRepository: ServicioRepository,
    private val sesionManager: SesionManager,
    private val storage: LocalStorage
) : CitaRepository {

    // Todas las citas del usuario = activas (/citas) + finalizadas (/historial)
    override suspend fun getCitas(usuarioId: String): Result<List<Cita>> = runCatching {
        val (activas, historial) = coroutineScope {
            val activasAsync = async { llamadaSegura { apiCita.getCitas(usuarioId) } }
            val historialAsync = async { llamadaSegura { apiCita.getHistorial(usuarioId) } }
            activasAsync.await() to historialAsync.await()
        }
        val lista = validarLista(activas, "Error al cargar citas") +
                validarLista(historial, "Error al cargar historial")

        completar(lista.distinctBy { it.id })
    }

    // La API no tiene GET /citas/{id}: se busca dentro de las citas del usuario logueado
    override suspend fun getCitaById(id: String): Result<Cita> = runCatching {
        getCitas(sesionManager.usuarioId()).getOrThrow().find { it.id == id }
            ?: throw Exception("No se encontró la cita")
    }

    override suspend fun insertarCita(cita: Cita): Result<Cita> = runCatching {
        // Una mascota no puede tener dos citas programadas a la misma hora
        val activas = validarLista(
            llamadaSegura { apiCita.getCitas(cita.usuarioId) },
            "Error al validar el horario"
        )
        val ocupado = activas.any {
            it.mascotaId == cita.mascotaId && it.fecha == cita.fecha && it.hora == cita.hora
        }
        if (ocupado) throw Exception("Tu mascota ya tiene una cita en ese horario")

        // El modelo Cita guarda el nombre del servicio; el id se busca en el catálogo
        val servicioId = servicioRepository.getServicios().getOrNull()
            ?.find { it.nombre == cita.servicio }?.id.orEmpty()

        val body = CitaInsertarDto(
            usuarioId = cita.usuarioId,
            mascotaId = cita.mascotaId,
            mascotaNombre = cita.mascotaNombre,
            servicioId = servicioId,
            servicioNombre = cita.servicio,
            fecha = cita.fecha,
            hora = cita.hora,
            notas = cita.observacion,
            precio = cita.precio,
            sede = cita.sede,
            codigo = "PAWSY-" + Random.nextInt(10000, 99999)
        )

        val response = llamadaSegura { apiCita.agendarCita(body) }
        if (!response.success || response.data == null) {
            throw Exception(response.message ?: "No se pudo agendar la cita")
        }
        val creada = response.data.toDomain()
        // Si la Lambda no devuelve los campos extra, se completan con lo que envió la app
        creada.copy(
            precio = if (creada.precio > 0) creada.precio else cita.precio,
            sede = creada.sede.ifBlank { cita.sede },
            codigo = if (response.data.codigo.isNullOrBlank()) body.codigo else creada.codigo
        )
    }

    override suspend fun actualizarEstado(cita: Cita, nuevoEstado: String): Result<Unit> = runCatching {
        val body = CitaEstadoDto(estado = EstadoCita.haciaApi(nuevoEstado))
        val response = llamadaSegura { apiCita.actualizarEstado(cita.id, body) }
        if (!response.success) {
            throw Exception(response.message ?: "Error al actualizar la cita")
        }
    }

    private fun validarLista(response: ApiResponseDto<List<CitaDto>>, error: String): List<Cita> {
        if (!response.success) throw Exception(response.message ?: error)
        return response.data.orEmpty().map { it.toDomain() }
    }

    // Rellena el precio (desde el catálogo de servicios) y si la cita ya fue calificada (local)
    private suspend fun completar(citas: List<Cita>): List<Cita> {
        val servicios = servicioRepository.getServicios().getOrNull().orEmpty()
        val calificadas = storage.leerLista("calificaciones", Calificacion::class.java)
            .map { it.citaId }
            .toSet()

        return citas.map { cita ->
            val precio = if (cita.precio > 0) cita.precio
            else servicios.find { it.nombre == cita.servicio }?.precio ?: 0.0
            cita.copy(precio = precio, calificada = cita.id in calificadas)
        }
    }
}
```

### `app/src/main/java/com/example/pawsy/data/repository/ProductoRepositoryImpl.kt`
```kotlin
package com.example.pawsy.data.repository

import com.example.pawsy.data.remote.api.ProductoApiService
import com.example.pawsy.data.remote.dto.ReservaInsertarDto
import com.example.pawsy.data.remote.dto.ReservaItemDto
import com.example.pawsy.data.remote.llamadaSegura
import com.example.pawsy.domain.model.ItemCarrito
import com.example.pawsy.domain.model.Producto
import com.example.pawsy.domain.repository.ProductoRepository
import javax.inject.Inject

// Catálogo y reservas en AWS (Cuenta 2): GET /tienda y POST /tienda
class ProductoRepositoryImpl @Inject constructor(
    private val apiProducto: ProductoApiService
) : ProductoRepository {

    override suspend fun getProductos(): Result<List<Producto>> = runCatching {
        val response = llamadaSegura { apiProducto.getProductos() }
        if (response.success) {
            response.data.orEmpty().map { it.toDomain() }
        } else {
            throw Exception(response.message ?: "Error al cargar productos")
        }
    }

    override suspend fun reservar(usuarioId: String, carrito: List<ItemCarrito>): Result<Unit> = runCatching {
        if (carrito.isEmpty()) throw Exception("El carrito está vacío")

        // 1) Verificar stock con los datos más recientes del servidor
        val productos = getProductos().getOrThrow()
        carrito.forEach { item ->
            val actual = productos.find { it.id == item.producto.id }
                ?: throw Exception("Producto no encontrado: ${item.producto.nombre}")
            if (actual.stock < item.cantidad) throw Exception("Stock insuficiente para ${item.producto.nombre}")
        }

        // 2) Armar el body con los items y el total
        val items = carrito.map { item ->
            ReservaItemDto(
                productoId = item.producto.id,
                nombre = item.producto.nombre,
                cantidad = item.cantidad,
                precioUnitario = item.producto.precio,
                subtotal = item.producto.precio * item.cantidad
            )
        }
        val body = ReservaInsertarDto(
            usuarioId = usuarioId,
            items = items,
            total = items.sumOf { it.subtotal }
        )

        // 3) Registrar la reserva en AWS
        val response = llamadaSegura { apiProducto.reservar(body) }
        if (!response.success) {
            throw Exception(response.message ?: "Error al reservar")
        }
    }
}
```
