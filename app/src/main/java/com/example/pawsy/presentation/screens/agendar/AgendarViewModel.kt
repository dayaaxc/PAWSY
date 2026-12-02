package com.example.pawsy.presentation.screens.agendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.domain.model.Cita
import com.example.pawsy.domain.model.Mascota
import com.example.pawsy.domain.model.Servicio
import com.example.pawsy.domain.usecase.GetMascotasUseCase
import com.example.pawsy.domain.usecase.GetServiciosUseCase
import com.example.pawsy.domain.usecase.InsertarCitaUseCase
import com.example.pawsy.presentation.common.SnackbarTipo
import com.example.pawsy.presentation.event.UiEvent
import com.example.pawsy.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AgendarViewModel @Inject constructor(
    private val getMascotasUseCase: GetMascotasUseCase,
    private val getServiciosUseCase: GetServiciosUseCase,
    private val insertarCitaUseCase: InsertarCitaUseCase,
    private val sesionManager: SesionManager,
    private val eventBus: UiEventBus
): ViewModel() {

    private val _agendarState = MutableStateFlow(AgendarUiState())
    val agendarState = _agendarState.asStateFlow()

    fun cargarDatos(){
        viewModelScope.launch {
            _agendarState.update { it.copy(estaCargando = true) }

            getMascotasUseCase()
                .onSuccess { mascotas ->
                    _agendarState.update {
                        it.copy(
                            listaMascotas = mascotas,
                            mascotaSeleccionada = it.mascotaSeleccionada ?: mascotas.firstOrNull()
                        )
                    }
                }
                .onFailure { error ->
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al cargar mascotas", SnackbarTipo.ERROR))
                }

            // Los servicios vienen de la BD (como los géneros del ejemplo)
            getServiciosUseCase()
                .onSuccess { servicios -> _agendarState.update { it.copy(listaServicios = servicios) } }
                .onFailure { error ->
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al cargar servicios", SnackbarTipo.ERROR))
                }

            _agendarState.update { it.copy(estaCargando = false) }
        }
    }

    fun onMascotaChange(mascota: Mascota) = _agendarState.update { it.copy(mascotaSeleccionada = mascota) }
    fun onServicioChange(servicio: Servicio) = _agendarState.update { it.copy(servicioSeleccionado = servicio) }
    fun onFechaChange(fecha: String) = _agendarState.update { it.copy(fecha = fecha) }
    fun onHoraChange(hora: String) = _agendarState.update { it.copy(hora = hora) }
    fun onSedeChange(sede: String) = _agendarState.update { it.copy(sede = sede) }
    fun onObservacionChange(value: String) = _agendarState.update { it.copy(observacion = value) }

    fun confirmarCita(onCitaCreada: (String) -> Unit){
        val state = _agendarState.value
        val mascota = state.mascotaSeleccionada
        val servicio = state.servicioSeleccionado

        if(mascota == null || servicio == null || state.fecha.isBlank() || state.hora.isBlank()){
            viewModelScope.launch {
                eventBus.lanzarEvento(UiEvent.MostrarSnackbar("Selecciona mascota, servicio, fecha y hora", SnackbarTipo.ERROR))
            }
            return
        }

        val cita = Cita(
            usuarioId = sesionManager.usuarioId(),
            mascotaId = mascota.id,
            mascotaNombre = mascota.nombre,
            servicio = servicio.nombre,
            precio = servicio.precio,
            fecha = state.fecha,
            hora = state.hora,
            sede = state.sede,
            observacion = state.observacion.trim()
        )

        viewModelScope.launch {
            _agendarState.update { it.copy(estaGuardando = true) }
            insertarCitaUseCase(cita)
                .onSuccess { citaCreada ->
                    // Se limpia el formulario para la próxima cita
                    _agendarState.update {
                        it.copy(estaGuardando = false, servicioSeleccionado = null, fecha = "", hora = "", observacion = "")
                    }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar("¡Cita confirmada con éxito!", SnackbarTipo.SUCCESS))
                    onCitaCreada(citaCreada.id)
                }
                .onFailure { error ->
                    _agendarState.update { it.copy(estaGuardando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al agendar", SnackbarTipo.ERROR))
                }
        }
    }
}
