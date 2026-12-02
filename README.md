# Pawsy – App Android (Jetpack Compose)

Gestión de citas y trazabilidad sanitaria para clínicas veterinarias.
Hecho con la **misma arquitectura del proyecto de ejemplo** (Clean Architecture + MVVM + Hilt + Retrofit + AWS).

## Antes de ejecutar

1. Abre la carpeta `Pawsy` en Android Studio y espera a que sincronice Gradle.
2. Monta el backend siguiendo `Pawsy_AWS/GUIA_AWS.md`.
3. La URL ya está configurada en `di/NetworkModule.kt` → `PAWSY_BASE_URL` = `https://k2d5if0jj9.execute-api.us-east-1.amazonaws.com/v1/`.
4. Run ▶. En el **Login** toca “Regístrate” para crear tu cuenta (se guarda en AWS, tabla `Pawsy_Usuarios`) y luego inicia sesión.

## Qué está en AWS y qué en el celular

| Dato | Dónde se guarda |
|---|---|
| Usuarios (login y registro) | **AWS** (`/auth/login`, `/auth/registro` → Lambda → DynamoDB `Pawsy_Usuarios`) |
| Mascotas | **AWS** (API Gateway → Lambda → DynamoDB `Pawsy_Mascotas`) |
| Sesión del usuario | Celular (`SesionManager`) |
| Vacunas, citas, reservas, calificaciones, stock | Celular (`LocalStorage`: SharedPreferences + Gson) |
| Servicios y productos | Fijos en la app (`DatosLocales.kt`) |

Gracias a la arquitectura, las pantallas no saben de dónde vienen los datos: solo cambia el `RepositoryImpl` que se inyecta en `NetworkModule`.

## Estructura (igual que el ejemplo del profesor)

```
com.example.pawsy
├── MainActivity.kt / PawsyApplication.kt
├── di/NetworkModule.kt                ← URL de AWS (mascotas), Retrofit y repositorios
├── data
│   ├── local/SesionManager.kt         ← guarda el usuario logueado
│   ├── local/LocalStorage.kt          ← guarda listas en el celular (JSON)
│   ├── local/DatosLocales.kt          ← catálogo de servicios y productos
│   ├── remote/api/MascotaApiService.kt← rutas Retrofit de AWS
│   ├── remote/dto/                    ← ApiResponseDto, ListaDataDto, MascotaDto, MascotaInsertarDto
│   ├── remote/LlamadaSegura.kt        ← muestra el "message" de error que manda la Lambda
│   └── repository/*RepositoryImpl.kt
├── domain
│   ├── model/                         ← Usuario, Mascota, Vacuna, Cita, Servicio, Producto, Calificacion
│   ├── repository/                    ← interfaces
│   └── usecase/                       ← un caso de uso por acción (LoginUseCase, InsertarCitaUseCase...)
├── presentation
│   ├── navigation/                    ← RutasNav, BottomNavItem, AppNavigation
│   ├── event/                         ← UiEvent, UiEventBus (Snackbars)
│   ├── common/                        ← AppScaffold, AppTopBar, AppBottomBar, CitaItem, VacunaItem, ProductoItem, QrImage...
│   └── screens/                       ← cada pantalla con Screen + UiState + ViewModel
│       ├── login / registro  (AWS: /auth/login y /auth/registro)
│       ├── inicio            (S.O.S, próxima cita, alertas de vacunas)
│       ├── mascotas          (pasaporte sanitario + trazabilidad)
│       ├── mascotaform / vacunaform
│       ├── agendar           (mascota, servicio, fecha, hora, sede)
│       ├── cita              (detalle con código QR, check-in, cancelar)
│       ├── tienda            (catálogo, carrito y reserva)
│       ├── historial         (citas por estado)
│       └── calificar         (1 a 5 estrellas + comentario)
├── ui/theme/                          ← colores Pawsy
└── util/                              ← Constantes (teléfono S.O.S, sedes, horarios) y FechaUtil
```

## Historias de usuario cubiertas

| HU | Dónde está |
|---|---|
| HU01 Agendar cita | `screens/agendar` |
| HU02 QR de check-in | `screens/cita` + `common/QrImage.kt` (librería ZXing) |
| HU03 Historial y alertas | `screens/mascotas` (trazabilidad) + `screens/inicio` (alertas ≤ 30 días o vencidas) |
| HU04 Emergencias S.O.S | `screens/inicio` (Llamar / Ver ruta). Datos en `util/Constantes.kt` |
| HU05 Tienda | `screens/tienda` (reserva y descuento de stock) |
| HU06 Calificación | `screens/calificar` (desde Historial o Detalle de cita cuando está ATENDIDA) |

## Flujo para la demo

Login → Mascotas → Añadir mascota → Registrar vacuna (pon una próxima dosis cercana para ver la alerta en Inicio) → Agendar cita → se muestra el **QR** → “Simular check‑in en recepción” → Historial → **Calificar atención** → Tienda → Añadir → Ver carrito → Confirmar reserva.

## Librerías agregadas respecto al ejemplo

- `com.google.zxing:core:3.5.3` para generar el QR.
- `com.google.code.gson:gson:2.11.0` para guardar listas en el celular (Retrofit ya la usaba por dentro).
