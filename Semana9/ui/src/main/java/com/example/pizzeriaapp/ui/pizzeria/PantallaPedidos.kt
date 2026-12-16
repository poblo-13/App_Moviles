
package com.example.pizzeriaapp.ui.pizzeria

import androidx.compose.foundation.horizontalScroll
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
import com.example.pizzeriaapp.model.pizzeria.Cliente
import com.example.pizzeriaapp.model.pizzeria.EstadoPedido
import kotlinx.coroutines.launch

@Composable
fun PantallaPedidos(viewModel: PedidosViewModel) {

    val scope = rememberCoroutineScope()
    var mostrarFormulario by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Gestión de pedidos",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        // BUSCAR PEDIDOS
        OutlinedTextField(
            value = viewModel.busqueda,
            onValueChange = viewModel::actualizarBusqueda,
            label = { Text("Buscar pedido, pizza o cliente") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // FILTROS DE ESTADO
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            FilterChip(
                selected = viewModel.filtroEstado == null,
                onClick = { viewModel.actualizarFiltro(null) },
                label = { Text("Todos") }
            )

            EstadoPedido.entries.forEach { estado ->

                FilterChip(
                    selected = viewModel.filtroEstado == estado,
                    onClick = {
                        viewModel.actualizarFiltro(estado)
                    },
                    label = {
                        Text(estado.descripcion)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // BOTÓN PARA REGISTRAR PEDIDOS
        Button(
            onClick = {
                viewModel.limpiarError()
                mostrarFormulario = true
            },
            enabled = viewModel.clientes.isNotEmpty() &&
                    !viewModel.procesando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Nuevo pedido")
        }

        if (viewModel.clientes.isEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Primero debes registrar un cliente.",
                color = MaterialTheme.colorScheme.secondary
            )
        }

        viewModel.mensajeError?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // LISTADO DE PEDIDOS
        if (viewModel.pedidosFiltrados.isEmpty()) {

            Text("No hay pedidos para mostrar")

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {

                items(
                    items = viewModel.pedidosFiltrados,
                    key = { it.id }
                ) { pedido ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {

                            Text(
                                text = "Pedido #${pedido.id}",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                "Cliente: ${
                                    viewModel.obtenerNombreCliente(
                                        pedido.clienteId
                                    )
                                }"
                            )

                            Text("Pizza: ${pedido.tipoPizza}")
                            Text("Tamaño: ${pedido.tamano}")
                            Text("Cantidad: ${pedido.cantidad}")

                            if (pedido.ingredientes.isNotBlank()) {
                                Text("Ingredientes: ${pedido.ingredientes}")
                            }

                            if (pedido.preferenciasEntrega.isNotBlank()) {
                                Text(
                                    "Entrega: ${pedido.preferenciasEntrega}"
                                )
                            }

                            HorizontalDivider()

                            Text(
                                text = "Estado: ${pedido.estado.descripcion}",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge
                            )

                            Text(
                                text = "Repartidor: ${
                                    viewModel.obtenerNombreRepartidor(
                                        pedido.repartidorId
                                    )
                                }"
                            )
                        }
                    }
                }
            }
        }
    }

    // FORMULARIO PARA NUEVOS PEDIDOS
    if (mostrarFormulario) {

        DialogoNuevoPedido(
            clientes = viewModel.clientes,
            procesando = viewModel.procesando,
            mensajeError = viewModel.mensajeError,

            onCancelar = {
                if (!viewModel.procesando) {
                    mostrarFormulario = false
                    viewModel.limpiarError()
                }
            },

            onGuardar = {
                    clienteId,
                    tipoPizza,
                    ingredientes,
                    tamano,
                    cantidad,
                    preferenciasEntrega ->

                scope.launch {

                    val guardado = viewModel.crearPedido(
                        clienteId = clienteId,
                        tipoPizza = tipoPizza,
                        ingredientes = ingredientes,
                        tamano = tamano,
                        cantidad = cantidad,
                        preferenciasEntrega = preferenciasEntrega
                    )

                    if (guardado) {
                        mostrarFormulario = false
                    }
                }
            }
        )
    }
}

@Composable
private fun DialogoNuevoPedido(
    clientes: List<Cliente>,
    procesando: Boolean,
    mensajeError: String?,
    onCancelar: () -> Unit,
    onGuardar: (Int, String, String, String, Int, String) -> Unit
) {

    var clienteSeleccionado by remember {
        mutableStateOf<Cliente?>(null)
    }

    var mostrarClientes by remember {
        mutableStateOf(false)
    }

    var tipoPizza by remember {
        mutableStateOf("")
    }

    var ingredientes by remember {
        mutableStateOf("")
    }

    var tamano by remember {
        mutableStateOf("Mediana")
    }

    var mostrarTamanos by remember {
        mutableStateOf(false)
    }

    var cantidad by remember {
        mutableStateOf("1")
    }

    var preferenciasEntrega by remember {
        mutableStateOf("")
    }

    AlertDialog(
        onDismissRequest = {
            if (!procesando) {
                onCancelar()
            }
        },

        title = {
            Text("Registrar nuevo pedido")
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // SELECCIONAR CLIENTE
                Text(
                    text = "Cliente",
                    style = MaterialTheme.typography.labelLarge
                )

                Box(modifier = Modifier.fillMaxWidth()) {

                    OutlinedButton(
                        onClick = {
                            mostrarClientes = true
                        },
                        enabled = !procesando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            clienteSeleccionado?.nombre
                                ?: "Seleccionar cliente"
                        )
                    }

                    DropdownMenu(
                        expanded = mostrarClientes,
                        onDismissRequest = {
                            mostrarClientes = false
                        }
                    ) {

                        clientes.forEach { cliente ->

                            DropdownMenuItem(
                                text = {
                                    Text(cliente.nombre)
                                },
                                onClick = {
                                    clienteSeleccionado = cliente
                                    mostrarClientes = false
                                }
                            )
                        }
                    }
                }

                // TIPO DE PIZZA
                OutlinedTextField(
                    value = tipoPizza,
                    onValueChange = {
                        tipoPizza = it
                    },
                    label = {
                        Text("Tipo de pizza")
                    },
                    placeholder = {
                        Text("Ejemplo: Pepperoni")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !procesando,
                    singleLine = true
                )

                // INGREDIENTES
                OutlinedTextField(
                    value = ingredientes,
                    onValueChange = {
                        ingredientes = it
                    },
                    label = {
                        Text("Ingredientes o modificaciones")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !procesando
                )

                // TAMAÑO
                Text(
                    text = "Tamaño",
                    style = MaterialTheme.typography.labelLarge
                )

                Box(modifier = Modifier.fillMaxWidth()) {

                    OutlinedButton(
                        onClick = {
                            mostrarTamanos = true
                        },
                        enabled = !procesando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tamano)
                    }

                    DropdownMenu(
                        expanded = mostrarTamanos,
                        onDismissRequest = {
                            mostrarTamanos = false
                        }
                    ) {

                        listOf(
                            "Personal",
                            "Mediana",
                            "Familiar"
                        ).forEach { opcion ->

                            DropdownMenuItem(
                                text = {
                                    Text(opcion)
                                },
                                onClick = {
                                    tamano = opcion
                                    mostrarTamanos = false
                                }
                            )
                        }
                    }
                }

                // CANTIDAD
                OutlinedTextField(
                    value = cantidad,
                    onValueChange = {
                        cantidad = it
                    },
                    label = {
                        Text("Cantidad")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !procesando,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                // PREFERENCIAS DE ENTREGA
                OutlinedTextField(
                    value = preferenciasEntrega,
                    onValueChange = {
                        preferenciasEntrega = it
                    },
                    label = {
                        Text("Preferencias de entrega")
                    },
                    placeholder = {
                        Text("Ejemplo: Entregar en portería")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !procesando
                )

                // VALIDACIONES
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

                    val cliente = clienteSeleccionado

                    if (cliente != null) {

                        onGuardar(
                            cliente.id,
                            tipoPizza,
                            ingredientes,
                            tamano,
                            cantidad.toIntOrNull() ?: 0,
                            preferenciasEntrega
                        )
                    }
                }
            ) {
                Text(
                    if (procesando) "Guardando..."
                    else "Guardar pedido"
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
