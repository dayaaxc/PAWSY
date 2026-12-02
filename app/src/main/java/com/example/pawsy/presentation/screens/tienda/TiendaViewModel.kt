package com.example.pawsy.presentation.screens.tienda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawsy.data.local.SesionManager
import com.example.pawsy.domain.model.ItemCarrito
import com.example.pawsy.domain.model.Producto
import com.example.pawsy.domain.usecase.GetProductosUseCase
import com.example.pawsy.domain.usecase.ReservarProductosUseCase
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
class TiendaViewModel @Inject constructor(
    private val getProductosUseCase: GetProductosUseCase,
    private val reservarProductosUseCase: ReservarProductosUseCase,
    private val sesionManager: SesionManager,
    private val eventBus: UiEventBus
): ViewModel() {

    private val _tiendaState = MutableStateFlow(TiendaUiState())
    val tiendaState = _tiendaState.asStateFlow()

    init {
        cargarProductos()
    }

    fun cargarProductos(){
        viewModelScope.launch {
            _tiendaState.update { it.copy(estaCargando = true) }
            getProductosUseCase()
                .onSuccess { productos -> _tiendaState.update { it.copy(listaProductos = productos, estaCargando = false) } }
                .onFailure { error ->
                    _tiendaState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al cargar productos", SnackbarTipo.ERROR))
                }
        }
    }

    fun onQueryChange(value: String) = _tiendaState.update { it.copy(query = value) }
    fun onCategoriaChange(value: String) = _tiendaState.update { it.copy(categoriaSeleccionada = value) }
    fun abrirCarrito() = _tiendaState.update { it.copy(mostrarCarrito = true) }
    fun cerrarCarrito() = _tiendaState.update { it.copy(mostrarCarrito = false) }

    fun agregarAlCarrito(producto: Producto){
        val carrito = _tiendaState.value.carrito
        val existente = carrito.find { it.producto.id == producto.id }
        if (existente != null && existente.cantidad >= producto.stock) {
            viewModelScope.launch {
                eventBus.lanzarEvento(UiEvent.MostrarSnackbar("No hay más stock de ${producto.nombre}", SnackbarTipo.WARNING))
            }
            return
        }
        val nuevoCarrito = if (existente != null) {
            carrito.map { if (it.producto.id == producto.id) it.copy(cantidad = it.cantidad + 1) else it }
        } else {
            carrito + ItemCarrito(producto, 1)
        }
        _tiendaState.update { it.copy(carrito = nuevoCarrito) }
        viewModelScope.launch {
            eventBus.lanzarEvento(UiEvent.MostrarSnackbar("${producto.nombre} añadido", SnackbarTipo.INFO))
        }
    }

    fun quitarDelCarrito(producto: Producto){
        val nuevoCarrito = _tiendaState.value.carrito
            .map { if (it.producto.id == producto.id) it.copy(cantidad = it.cantidad - 1) else it }
            .filter { it.cantidad > 0 }
        _tiendaState.update { it.copy(carrito = nuevoCarrito, mostrarCarrito = nuevoCarrito.isNotEmpty()) }
    }

    // HU05: reservar los productos para recogerlos en la clínica
    fun reservar(){
        val state = _tiendaState.value
        if (state.carrito.isEmpty()) return
        viewModelScope.launch {
            _tiendaState.update { it.copy(estaReservando = true) }
            reservarProductosUseCase(sesionManager.usuarioId(), state.carrito)
                .onSuccess {
                    _tiendaState.update { it.copy(estaReservando = false, carrito = emptyList(), mostrarCarrito = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar("¡Reserva registrada! Recógela en la clínica", SnackbarTipo.SUCCESS))
                    cargarProductos()
                }
                .onFailure { error ->
                    _tiendaState.update { it.copy(estaReservando = false) }
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(error.message ?: "Error al reservar", SnackbarTipo.ERROR))
                }
        }
    }
}
