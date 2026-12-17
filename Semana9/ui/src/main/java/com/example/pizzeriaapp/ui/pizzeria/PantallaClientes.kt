package com.example.pizzeriaapp.ui.pizzeria

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.pizzeria.Cliente
import kotlinx.coroutines.launch

@Composable
fun PantallaClientes(
    viewModel: ClientesViewModel,
    autenticacionViewModel: AutenticacionViewModel
) {
    val scope = rememberCoroutineScope()

    var mostrarFormulario by remember {
        mutableStateOf(false)
    }

    var clienteEditando by remember {
        mutableStateOf<Cliente?>(null)
    }

    var clienteEliminar by remember {
        mutableStateOf<Cliente?>(null)
    }

    // Cliente seleccionado para vincular con una cuenta.
    var clienteParaVincular by remember {
        mutableStateOf<Cliente?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Gestión de clientes",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        // BUSCADOR DE CLIENTES
        OutlinedTextField(
            value = viewModel.busqueda,
            onValueChange = viewModel::actualizarBusqueda,
            label = {
                Text("Buscar por nombre o teléfono")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // BOTÓN PARA AGREGAR CLIENTES
        Button(
            onClick = {
                viewModel.limpiarError()
                clienteEditando = null
                mostrarFormulario = true
            },
            enabled = !viewModel.procesando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar cliente")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // LISTADO DE CLIENTES
        if (viewModel.clientesFiltrados.isEmpty()) {

            Text("No hay clientes para mostrar")

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(
                    items = viewModel.clientesFiltrados,
                    key = { it.id }
                ) { cliente ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = cliente.nombre,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                "Teléfono: ${cliente.telefono}"
                            )

                            Text(
                                "Dirección: ${cliente.direccion}"
                            )

                            if (cliente.preferenciasCompra.isNotBlank()) {
                                Text(
                                    "Preferencias: ${cliente.preferenciasCompra}"
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                // EDITAR CLIENTE
                                OutlinedButton(
                                    onClick = {
                                        viewModel.limpiarError()
                                        clienteEditando = cliente
                                        mostrarFormulario = true
                                    },
                                    enabled = !viewModel.procesando
                                ) {
                                    Text("Editar")
                                }

                                // ELIMINAR CLIENTE
                                TextButton(
                                    onClick = {
                                        viewModel.limpiarError()
                                        clienteEliminar = cliente
                                    },
                                    enabled = !viewModel.procesando
                                ) {
                                    Text("Eliminar")
                                }
                            }

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            // VINCULAR CUENTA CON CLIENTE
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        autenticacionViewModel.limpiarError()

                                        val cargadas =
                                            autenticacionViewModel
                                                .cargarCuentasSinVincular()

                                        if (cargadas) {
                                            clienteParaVincular = cliente
                                        }
                                    }
                                },
                                enabled = !autenticacionViewModel.procesando,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Vincular cuenta")
                            }
                        }
                    }
                }
            }
        }
    }

    // VINCULAR UNA CUENTA DE ACCESO A UN CLIENTE EXISTENTE.
    clienteParaVincular?.let { cliente ->
        var cuentaSeleccionadaId by remember(cliente.id) {
            mutableStateOf<Int?>(null)
        }

        AlertDialog(
            onDismissRequest = {
                if (!autenticacionViewModel.procesando) {
                    clienteParaVincular = null
                    autenticacionViewModel.limpiarError()
                }
            },
            title = { Text("Vincular cuenta") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Cliente: ${cliente.nombre}")
                    Text("Selecciona la cuenta que pertenece a esta persona.")

                    if (autenticacionViewModel.cuentasSinVincular.isEmpty()) {
                        Text(
                            "No hay cuentas de tipo CLIENTE pendientes de vinculación.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        autenticacionViewModel.cuentasSinVincular.forEach { cuenta ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = cuentaSeleccionadaId == cuenta.id,
                                    onClick = { cuentaSeleccionadaId = cuenta.id },
                                    enabled = !autenticacionViewModel.procesando
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cuenta.nombre)
                                    Text(
                                        cuenta.correo,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    autenticacionViewModel.mensajeError?.let { error ->
                        Text(error, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !autenticacionViewModel.procesando &&
                            cuentaSeleccionadaId != null,
                    onClick = {
                        val cuentaId = cuentaSeleccionadaId ?: return@TextButton
                        scope.launch {
                            val vinculada = autenticacionViewModel.vincularCliente(
                                usuarioId = cuentaId,
                                clienteId = cliente.id
                            )
                            if (vinculada) {
                                clienteParaVincular = null
                            }
                        }
                    }
                ) {
                    Text(if (autenticacionViewModel.procesando) "Vinculando..." else "Vincular")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        clienteParaVincular = null
                        autenticacionViewModel.limpiarError()
                    },
                    enabled = !autenticacionViewModel.procesando
                ) { Text("Cancelar") }
            }
        )
    }

    // FORMULARIO PARA CREAR O EDITAR CLIENTES
    if (mostrarFormulario) {

        FormularioClienteDialog(
            cliente = clienteEditando,
            mensajeError = viewModel.mensajeError,
            procesando = viewModel.procesando,

            onCancelar = {
                if (!viewModel.procesando) {
                    mostrarFormulario = false
                    viewModel.limpiarError()
                }
            },

            onGuardar = { nombre, telefono, direccion, preferencias ->

                // ROOM: OPERACIÓN ASÍNCRONA
                scope.launch {

                    val guardado = viewModel.guardarCliente(
                        id = clienteEditando?.id,
                        nombre = nombre,
                        telefono = telefono,
                        direccion = direccion,
                        preferenciasCompra = preferencias
                    )

                    if (guardado) {
                        mostrarFormulario = false
                    }
                }
            }
        )
    }

    // CONFIRMACIÓN PARA ELIMINAR CLIENTES
    clienteEliminar?.let { cliente ->

        AlertDialog(
            onDismissRequest = {
                if (!viewModel.procesando) {
                    clienteEliminar = null
                    viewModel.limpiarError()
                }
            },

            title = {
                Text("Eliminar cliente")
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "¿Seguro que deseas eliminar a ${cliente.nombre}?"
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

                        // ROOM: ELIMINACIÓN ASÍNCRONA
                        scope.launch {

                            val eliminado =
                                viewModel.eliminarCliente(cliente.id)

                            if (eliminado) {
                                clienteEliminar = null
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
                        clienteEliminar = null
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
private fun FormularioClienteDialog(
    cliente: Cliente?,
    mensajeError: String?,
    procesando: Boolean,
    onCancelar: () -> Unit,
    onGuardar: (String, String, String, String) -> Unit
) {

    var nombre by remember(cliente?.id) {
        mutableStateOf(cliente?.nombre.orEmpty())
    }

    var telefono by remember(cliente?.id) {
        mutableStateOf(cliente?.telefono.orEmpty())
    }

    var direccion by remember(cliente?.id) {
        mutableStateOf(cliente?.direccion.orEmpty())
    }

    var preferencias by remember(cliente?.id) {
        mutableStateOf(cliente?.preferenciasCompra.orEmpty())
    }

    AlertDialog(
        onDismissRequest = {
            if (!procesando) {
                onCancelar()
            }
        },

        title = {
            Text(
                if (cliente == null) {
                    "Nuevo cliente"
                } else {
                    "Editar cliente"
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
                    Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                    },
                    label = {
                        Text("Nombre")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !procesando,
                    singleLine = true
                )

                OutlinedTextField(
                    value = telefono,
                    onValueChange = {
                        telefono = it
                    },
                    label = {
                        Text("Teléfono")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !procesando,
                    singleLine = true
                )

                OutlinedTextField(
                    value = direccion,
                    onValueChange = {
                        direccion = it
                    },
                    label = {
                        Text("Dirección")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !procesando
                )

                OutlinedTextField(
                    value = preferencias,
                    onValueChange = {
                        preferencias = it
                    },
                    label = {
                        Text("Preferencias de compra (opcional)")
                    },
                    placeholder = {
                        Text("Ej: sin aceitunas, prefiere tamaño familiar")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !procesando
                )

                // MOSTRAR ERRORES DE VALIDACIÓN
                if (mensajeError != null) {

                    Text(
                        text = mensajeError,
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
                        direccion,
                        preferencias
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
