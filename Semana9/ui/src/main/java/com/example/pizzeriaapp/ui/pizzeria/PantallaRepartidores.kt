
package com.example.pizzeriaapp.ui.pizzeria

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.pizzeria.Repartidor
import kotlinx.coroutines.launch

@Composable
fun PantallaRepartidores(
    viewModel: PedidosViewModel
) {

    val scope = rememberCoroutineScope()

    var mostrarFormulario by remember {
        mutableStateOf(false)
    }

    var repartidorEditando by remember {
        mutableStateOf<Repartidor?>(null)
    }

    var repartidorEliminar by remember {
        mutableStateOf<Repartidor?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Gestión de repartidores",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Administra el personal encargado " +
                    "de entregar los pedidos.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // REGISTRAR UN REPARTIDOR
        Button(
            onClick = {
                viewModel.limpiarError()
                repartidorEditando = null
                mostrarFormulario = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.procesando
        ) {
            Text("Agregar repartidor")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // CONTADOR DE REPARTIDORES
        val total = viewModel.repartidores.size

        val disponibles = viewModel.repartidores.count {
            it.disponible
        }

        Text(
            text = "Repartidores: $total | Disponibles: $disponibles",
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        // MENSAJE DE ERROR
        if (
            !mostrarFormulario &&
            repartidorEliminar == null &&
            viewModel.mensajeError != null
        ) {
            Text(
                text = viewModel.mensajeError.orEmpty(),
                color = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // LISTADO
        if (viewModel.repartidores.isEmpty()) {

            Text(
                text = "Todavía no hay repartidores registrados."
            )

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {

                items(
                    items = viewModel.repartidores,
                    key = { it.id }
                ) { repartidor ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            Text(
                                text = repartidor.nombre,
                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Teléfono: ${repartidor.telefono}"
                            )

                            HorizontalDivider()

                            // DISPONIBILIDAD
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = "Disponibilidad",
                                        style =
                                            MaterialTheme.typography.labelLarge
                                    )

                                    Text(
                                        text = if (repartidor.disponible) {
                                            "Disponible"
                                        } else {
                                            "No disponible"
                                        },
                                        color = if (repartidor.disponible) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
                                    )
                                }

                                Switch(
                                    checked = repartidor.disponible,
                                    enabled = !viewModel.procesando,
                                    onCheckedChange = { disponible ->

                                        scope.launch {

                                            viewModel.actualizarRepartidor(
                                                repartidor.copy(
                                                    disponible = disponible
                                                )
                                            )
                                        }
                                    }
                                )
                            }

                            HorizontalDivider()

                            // EDITAR Y ELIMINAR
                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                OutlinedButton(
                                    enabled = !viewModel.procesando,
                                    onClick = {
                                        viewModel.limpiarError()
                                        repartidorEditando = repartidor
                                        mostrarFormulario = true
                                    }
                                ) {
                                    Text("Editar")
                                }

                                TextButton(
                                    enabled = !viewModel.procesando,
                                    onClick = {
                                        viewModel.limpiarError()
                                        repartidorEliminar = repartidor
                                    }
                                ) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // FORMULARIO PARA REGISTRAR O EDITAR
    if (mostrarFormulario) {

        FormularioRepartidorDialog(
            repartidor = repartidorEditando,
            procesando = viewModel.procesando,
            mensajeError = viewModel.mensajeError,

            onCancelar = {
                if (!viewModel.procesando) {
                    mostrarFormulario = false
                    viewModel.limpiarError()
                }
            },

            onGuardar = { nombre, telefono, disponible ->

                scope.launch {

                    val guardado = if (
                        repartidorEditando == null
                    ) {

                        viewModel.agregarRepartidor(
                            nombre = nombre,
                            telefono = telefono,
                            disponible = disponible
                        )

                    } else {

                        viewModel.actualizarRepartidor(
                            repartidorEditando!!.copy(
                                nombre = nombre,
                                telefono = telefono,
                                disponible = disponible
                            )
                        )
                    }

                    if (guardado) {
                        mostrarFormulario = false
                        repartidorEditando = null
                    }
                }
            }
        )
    }

    // CONFIRMACIÓN DE ELIMINACIÓN
    repartidorEliminar?.let { repartidor ->

        AlertDialog(
            onDismissRequest = {
                if (!viewModel.procesando) {
                    repartidorEliminar = null
                    viewModel.limpiarError()
                }
            },

            title = {
                Text("Eliminar repartidor")
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "¿Seguro que deseas eliminar a " +
                                "${repartidor.nombre}?"
                    )

                    Text(
                        "Si tiene pedidos registrados, " +
                                "no se permitirá su eliminación.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    viewModel.mensajeError?.let { error ->

                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(
                    enabled = !viewModel.procesando,
                    onClick = {

                        scope.launch {

                            val eliminado =
                                viewModel.eliminarRepartidor(
                                    repartidor.id
                                )

                            if (eliminado) {
                                repartidorEliminar = null
                            }
                        }
                    }
                ) {

                    Text(
                        if (viewModel.procesando) {
                            "Eliminando..."
                        } else {
                            "Eliminar"
                        }
                    )
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !viewModel.procesando,
                    onClick = {
                        repartidorEliminar = null
                        viewModel.limpiarError()
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun FormularioRepartidorDialog(
    repartidor: Repartidor?,
    procesando: Boolean,
    mensajeError: String?,
    onCancelar: () -> Unit,
    onGuardar: (String, String, Boolean) -> Unit
) {

    var nombre by remember(repartidor?.id) {
        mutableStateOf(repartidor?.nombre.orEmpty())
    }

    var telefono by remember(repartidor?.id) {
        mutableStateOf(repartidor?.telefono.orEmpty())
    }

    var disponible by remember(repartidor?.id) {
        mutableStateOf(repartidor?.disponible ?: true)
    }

    AlertDialog(
        onDismissRequest = {
            if (!procesando) {
                onCancelar()
            }
        },

        title = {
            Text(
                if (repartidor == null) {
                    "Nuevo repartidor"
                } else {
                    "Editar repartidor"
                }
            )
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // NOMBRE
                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                    },
                    label = {
                        Text("Nombre del repartidor")
                    },
                    enabled = !procesando,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // TELÉFONO
                OutlinedTextField(
                    value = telefono,
                    onValueChange = {
                        telefono = it
                    },
                    label = {
                        Text("Teléfono")
                    },
                    enabled = !procesando,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    )
                )

                // DISPONIBILIDAD
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Disponible",
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = disponible,
                        enabled = !procesando,
                        onCheckedChange = {
                            disponible = it
                        }
                    )
                }

                // ERRORES DE VALIDACIÓN
                mensajeError?.let { error ->

                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                enabled = !procesando,
                onClick = {

                    onGuardar(
                        nombre,
                        telefono,
                        disponible
                    )
                }
            ) {

                Text(
                    if (procesando) {
                        "Guardando..."
                    } else {
                        "Guardar"
                    }
                )
            }
        },

        dismissButton = {

            TextButton(
                enabled = !procesando,
                onClick = onCancelar
            ) {
                Text("Cancelar")
            }
        }
    )
}
