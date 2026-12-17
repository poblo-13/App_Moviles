package com.example.pizzeriaapp.ui.pizzeria

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Administración local de promociones.
 * onPromocionCreada se conectará posteriormente a las notificaciones.
 */
@Composable
fun PantallaPromociones(
    viewModel: PromocionesViewModel,
    onPromocionCreada: (Int, String, String) -> Unit = { _, _, _ -> }
) {
    val scope = rememberCoroutineScope()
    var mostrarFormulario by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Gestión de promociones",
            style = MaterialTheme.typography.headlineSmall
        )

        Button(
            onClick = {
                viewModel.limpiarError()
                mostrarFormulario = true
            },
            enabled = !viewModel.procesando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Nueva promoción")
        }

        viewModel.mensajeError?.let { error ->
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        if (viewModel.promociones.isEmpty()) {
            Text("Todavía no hay promociones registradas.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viewModel.promociones, key = { it.id }) { promocion ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                promocion.titulo,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(promocion.descripcion)
                            Text(
                                "Descuento: ${promocion.descuentoPorcentaje} %",
                                style = MaterialTheme.typography.labelLarge
                            )
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    if (promocion.activa) "Activa" else "Inactiva",
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = promocion.activa,
                                    enabled = !viewModel.procesando,
                                    onCheckedChange = { nuevoEstado ->
                                        scope.launch {
                                            viewModel.cambiarEstado(promocion.id, nuevoEstado)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {
        var titulo by remember { mutableStateOf("") }
        var descripcion by remember { mutableStateOf("") }
        var descuento by remember { mutableStateOf("") }
        var errorFormulario by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = {
                if (!viewModel.procesando) {
                    mostrarFormulario = false
                    viewModel.limpiarError()
                }
            },
            title = { Text("Nueva promoción") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = {
                            titulo = it
                            errorFormulario = null
                        },
                        label = { Text("Título") },
                        singleLine = true,
                        enabled = !viewModel.procesando,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = {
                            descripcion = it
                            errorFormulario = null
                        },
                        label = { Text("Descripción") },
                        enabled = !viewModel.procesando,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = descuento,
                        onValueChange = {
                            descuento = it.filter(Char::isDigit).take(3)
                            errorFormulario = null
                        },
                        label = { Text("Descuento (%)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        enabled = !viewModel.procesando,
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorFormulario?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                    viewModel.mensajeError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !viewModel.procesando,
                    onClick = {
                        val porcentaje = descuento.toIntOrNull()
                        when {
                            titulo.isBlank() -> errorFormulario = "Ingresa un título."
                            descripcion.isBlank() -> errorFormulario = "Ingresa una descripción."
                            porcentaje == null || porcentaje !in 1..100 ->
                                errorFormulario = "El descuento debe estar entre 1 y 100 %."
                            else -> scope.launch {
                                val id = viewModel.crearPromocion(
                                    titulo = titulo,
                                    descripcion = descripcion,
                                    descuentoPorcentaje = porcentaje
                                )
                                if (id != null) {
                                    mostrarFormulario = false
                                    onPromocionCreada(id.toInt(), titulo.trim(), descripcion.trim())
                                }
                            }
                        }
                    }
                ) {
                    Text(if (viewModel.procesando) "Guardando..." else "Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !viewModel.procesando,
                    onClick = {
                        mostrarFormulario = false
                        viewModel.limpiarError()
                    }
                ) { Text("Cancelar") }
            }
        )
    }
}
