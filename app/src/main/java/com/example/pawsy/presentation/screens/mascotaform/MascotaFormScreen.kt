package com.example.pawsy.presentation.screens.mascotaform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.pawsy.presentation.common.CargandoScreen
import com.example.pawsy.ui.theme.PawsyAzul
import com.example.pawsy.ui.theme.PawsyAzulOscuro
import com.example.pawsy.ui.theme.PawsyGris
import com.example.pawsy.util.Constantes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MascotaFormScreen(onSuccess:() -> Unit, viewModel: MascotaFormViewModel = hiltViewModel()) {
    val formState by viewModel.formState.collectAsState()
    var estadoDropDown by remember { mutableStateOf(false) }

    if(formState.estaCargando){
        CargandoScreen()
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if(formState.estaEditando) "Editar Mascota" else "Nueva Mascota",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PawsyAzulOscuro
        )
        Text("Estos datos forman el pasaporte sanitario digital.", fontSize = 13.sp, color = PawsyGris)

        OutlinedTextField(
            value = formState.nombre,
            onValueChange = viewModel::onNombreChange,
            label = { Text("Nombre *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = estadoDropDown,
            onExpandedChange = { estadoDropDown = !estadoDropDown },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = formState.especie,
                onValueChange = {},
                readOnly = true,
                label = { Text("Especie *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(estadoDropDown) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.menuAnchor(
                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                    enabled = true
                ).fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = estadoDropDown,
                onDismissRequest = { estadoDropDown = false }
            ) {
                Constantes.ESPECIES.forEach { especie ->
                    DropdownMenuItem(
                        text = { Text(especie) },
                        onClick = {
                            viewModel.onEspecieChange(especie)
                            estadoDropDown = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = formState.raza,
            onValueChange = viewModel::onRazaChange,
            label = { Text("Raza *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = formState.edad,
                onValueChange = viewModel::onEdadChange,
                label = { Text("Edad *") },
                placeholder = { Text("Ej: 10 meses") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.peso,
                onValueChange = viewModel::onPesoChange,
                label = { Text("Peso (kg) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = formState.microchip,
            onValueChange = viewModel::onMicrochipChange,
            label = { Text("N° de microchip (opcional)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("¿Está esterilizado?", fontWeight = FontWeight.SemiBold, color = PawsyAzulOscuro)
                Text("Castración / esterilización", fontSize = 12.sp, color = PawsyGris)
            }
            Switch(checked = formState.esterilizado, onCheckedChange = viewModel::onEsterilizadoChange)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = { viewModel.guardarMascota(onSuccess) },
            colors = ButtonDefaults.buttonColors(containerColor = PawsyAzul),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(if(formState.estaEditando) "Actualizar" else "Guardar", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = { viewModel.cancelar(onSuccess) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Cancelar")
        }
    }
}
