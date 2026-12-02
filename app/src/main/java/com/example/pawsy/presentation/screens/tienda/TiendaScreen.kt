package com.example.pawsy.presentation.screens.tienda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.pawsy.presentation.common.CargandoScreen
import com.example.pawsy.presentation.common.ProductoItem
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.ui.theme.PawsyVerde
import com.example.pawsy.ui.theme.PawsyVerdeClaro

@Composable
fun TiendaScreen(viewModel: TiendaViewModel = hiltViewModel()) {
    val state by viewModel.tiendaState.collectAsState()

    if (state.estaCargando) {
        CargandoScreen()
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Buscador
            item(span = { GridItemSpan(maxLineSpan) }) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = { Text("Buscar medicamentos, alimentos...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Banner de beneficio
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(PawsyVerdeClaro, RoundedCornerShape(14.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, tint = PawsyVerde)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("BENEFICIO PAWSY", fontWeight = FontWeight.Bold, color = PawsyVerde, fontSize = 13.sp)
                        Text("Reserva en la app y recoge en tu próxima cita", fontSize = 12.sp, color = PawsyAzulOscuro)
                    }
                }
            }

            // Categorías
            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.categorias) { categoria ->
                        FilterChip(
                            selected = state.categoriaSeleccionada == categoria,
                            onClick = { viewModel.onCategoriaChange(categoria) },
                            label = { Text(categoria) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PawsyAzul,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Productos destacados", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PawsyAzulOscuro)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("${state.productosFiltrados.size} disponibles", fontSize = 12.sp, color = PawsyGris)
                }
            }

            items(state.productosFiltrados, key = { it.id }) { producto ->
                ProductoItem(producto = producto, onAgregar = { viewModel.agregarAlCarrito(producto) })
            }
        }

        // Barra flotante del carrito
        if (state.carrito.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp)
                    .background(PawsyAzulOscuro, RoundedCornerShape(18.dp))
                    .clickable { viewModel.abrirCarrito() }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${state.cantidadCarrito} productos", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                    Text("S/ %.2f".format(state.totalCarrito), fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                }
                Row(
                    modifier = Modifier.background(PawsyAzul, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ver carrito", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    // Diálogo del carrito
    if (state.mostrarCarrito) {
        AlertDialog(
            onDismissRequest = { viewModel.cerrarCarrito() },
            title = { Text("Tu reserva") },
            text = {
                Column {
                    state.carrito.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.producto.nombre, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("S/ %.2f c/u".format(item.producto.precio), fontSize = 12.sp, color = PawsyGris)
                            }
                            IconButton(onClick = { viewModel.quitarDelCarrito(item.producto) }) {
                                Icon(Icons.Default.Remove, contentDescription = "Quitar")
                            }
                            Text("${item.cantidad}", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { viewModel.agregarAlCarrito(item.producto) }) {
                                Icon(Icons.Default.Add, contentDescription = "Agregar")
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row {
                        Text("Total", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("S/ %.2f".format(state.totalCarrito), fontWeight = FontWeight.Bold, color = PawsyAzul)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Los fármacos con receta se validan con la ficha clínica de tu mascota al recoger.",
                        fontSize = 11.sp, color = PawsyGris
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.reservar() }, enabled = !state.estaReservando) {
                    Text(if (state.estaReservando) "Reservando..." else "Confirmar reserva", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cerrarCarrito() }) { Text("Seguir comprando") }
            }
        )
    }
}
