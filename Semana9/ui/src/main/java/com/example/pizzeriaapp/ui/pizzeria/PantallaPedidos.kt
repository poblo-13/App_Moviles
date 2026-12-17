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
import com.example.pizzeriaapp.model.pizzeria.Pedido
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Catálogo único para los formularios de creación y edición.
private val opcionesPizza = listOf(
    "Pepperoni",
    "Cuatro Quesos",
    "Napolitana",
    "Todas las Carnes",
    "Pollo al Pesto"
)

/** Permite seleccionar una pizza sin introducir nombres manualmente. */
@Composable
private fun SelectorTipoPizza(
    seleccion: String,
    habilitado: Boolean,
    alSeleccionar: (String) -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }

    Text(
        text = "Tipo de pizza",
        style = MaterialTheme.typography.labelLarge
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { menuAbierto = true },
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(seleccion.ifBlank { "Seleccionar pizza" })
        }

        DropdownMenu(
            expanded = menuAbierto,
            onDismissRequest = { menuAbierto = false }
        ) {
            opcionesPizza.forEach { pizza ->
                DropdownMenuItem(
                    text = { Text(pizza) },
                    onClick = {
                        alSeleccionar(pizza)
                        menuAbierto = false
                    }
                )
            }
        }
    }
}

@Composable
fun PantallaPedidos(
    viewModel: PedidosViewModel,
    onEstadoActualizado: (Pedido, EstadoPedido) -> Unit = { _, _ -> }
) {

    val scope = rememberCoroutineScope()
    var mostrarFormulario by remember { mutableStateOf(false) }
    var pedidoParaCambiarEstado by remember { mutableStateOf<Pedido?>(null) }
    var pedidoParaVerHistorial by remember { mutableStateOf<Pedido?>(null) }
    var pedidoParaEditar by remember { mutableStateOf<Pedido?>(null) }
    var pedidoParaEliminar by remember { mutableStateOf<Pedido?>(null) }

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

                            // ASIGNACIÓN DE REPARTIDOR
                            // Solo se permite mientras el pedido está en preparación.
                            if (pedido.estado == EstadoPedido.EN_PREPARACION) {

                                var mostrarRepartidores by remember(pedido.id) {
                                    mutableStateOf(false)
                                }

                                val disponibles = viewModel.repartidores.filter {
                                    it.disponible
                                }

                                Box {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.limpiarError()
                                            mostrarRepartidores = true
                                        },
                                        enabled = !viewModel.procesando &&
                                                disponibles.isNotEmpty()
                                    ) {
                                        Text(
                                            if (pedido.repartidorId == null) {
                                                "Asignar repartidor"
                                            } else {
                                                "Cambiar repartidor"
                                            }
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = mostrarRepartidores,
                                        onDismissRequest = {
                                            mostrarRepartidores = false
                                        }
                                    ) {
                                        disponibles.forEach { repartidor ->
                                            DropdownMenuItem(
                                                text = { Text(repartidor.nombre) },
                                                onClick = {
                                                    mostrarRepartidores = false

                                                    scope.launch {
                                                        viewModel.asignarRepartidor(
                                                            pedidoId = pedido.id,
                                                            repartidorId = repartidor.id
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }

                                if (disponibles.isEmpty()) {
                                    Text(
                                        text = "No hay repartidores disponibles. " +
                                                "Activa uno en la pestaña Repartidores.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }

                            // AVANZAR EL PEDIDO A SU SIGUIENTE ESTADO
                            val siguienteEstado = when (pedido.estado) {
                                EstadoPedido.EN_PREPARACION -> EstadoPedido.EN_CAMINO
                                EstadoPedido.EN_CAMINO -> EstadoPedido.ENTREGADO
                                EstadoPedido.ENTREGADO -> null
                            }

                            if (siguienteEstado != null) {
                                val tieneRepartidor = pedido.repartidorId != null
                                val puedeAvanzar =
                                    pedido.estado != EstadoPedido.EN_PREPARACION || tieneRepartidor

                                Button(
                                    onClick = {
                                        viewModel.limpiarError()
                                        pedidoParaCambiarEstado = pedido
                                    },
                                    enabled = !viewModel.procesando && puedeAvanzar,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        when (siguienteEstado) {
                                            EstadoPedido.EN_CAMINO -> "Marcar en camino"
                                            EstadoPedido.ENTREGADO -> "Marcar entregado"
                                            EstadoPedido.EN_PREPARACION -> "Actualizar estado"
                                        }
                                    )
                                }

                                if (!puedeAvanzar) {
                                    Text(
                                        "Debes asignar un repartidor antes de enviar el pedido.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            } else {
                                Text(
                                    "Entrega completada",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            // VER REGISTRO DE LOS CAMBIOS DE ESTADO
                            OutlinedButton(
                                onClick = {
                                    pedidoParaVerHistorial = pedido
                                },
                                enabled = !viewModel.procesando
                            ) {
                                Text("Ver historial")
                            }

                            // GESTIÓN SEGURA: NO MODIFICAR NI BORRAR ENTREGADOS
                            if (pedido.estado != EstadoPedido.ENTREGADO) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.limpiarError()
                                            pedidoParaEditar = pedido
                                        },
                                        enabled = !viewModel.procesando
                                    ) {
                                        Text("Editar")
                                    }

                                    TextButton(
                                        onClick = {
                                            viewModel.limpiarError()
                                            pedidoParaEliminar = pedido
                                        },
                                        enabled = !viewModel.procesando
                                    ) {
                                        Text(
                                            "Eliminar",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    "Pedido entregado: edición y eliminación deshabilitadas.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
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

    // EDITAR DATOS DE UN PEDIDO QUE AÚN NO ESTÁ ENTREGADO
    pedidoParaEditar?.let { pedido ->
        DialogoEditarPedido(
            pedido = pedido,
            nombreCliente = viewModel.obtenerNombreCliente(pedido.clienteId),
            procesando = viewModel.procesando,
            mensajeError = viewModel.mensajeError,
            onCancelar = {
                if (!viewModel.procesando) {
                    pedidoParaEditar = null
                    viewModel.limpiarError()
                }
            },
            onGuardar = { tipoPizza, ingredientes, tamano, cantidad, preferenciasEntrega ->
                scope.launch {
                    val actualizado = viewModel.actualizarPedido(
                        pedidoId = pedido.id,
                        tipoPizza = tipoPizza,
                        ingredientes = ingredientes,
                        tamano = tamano,
                        cantidad = cantidad,
                        preferenciasEntrega = preferenciasEntrega
                    )
                    if (actualizado) {
                        pedidoParaEditar = null
                    }
                }
            }
        )
    }

    // ELIMINACIÓN CON CONFIRMACIÓN Y ADVERTENCIA SOBRE EL HISTORIAL
    pedidoParaEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = {
                if (!viewModel.procesando) {
                    pedidoParaEliminar = null
                    viewModel.limpiarError()
                }
            },
            title = { Text("¿Eliminar pedido #${pedido.id}?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pizza: ${pedido.tipoPizza}")
                    Text(
                        "Esta acción es permanente: también se eliminará " +
                                "el historial de estados de este pedido."
                    )
                    viewModel.mensajeError?.let { error ->
                        Text(error, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !viewModel.procesando,
                    onClick = {
                        scope.launch {
                            // Comprobamos de nuevo para no borrar un pedido que
                            // haya pasado a ENTREGADO mientras el diálogo estaba abierto.
                            val actual = viewModel.pedidos.firstOrNull { it.id == pedido.id }
                            if (actual?.estado == EstadoPedido.ENTREGADO) {
                                pedidoParaEliminar = null
                            } else if (actual != null) {
                                val eliminado = viewModel.eliminarPedido(pedido.id)
                                if (eliminado) {
                                    pedidoParaEliminar = null
                                }
                            } else {
                                pedidoParaEliminar = null
                            }
                        }
                    }
                ) {
                    Text(
                        if (viewModel.procesando) "Eliminando..." else "Sí, eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !viewModel.procesando,
                    onClick = {
                        pedidoParaEliminar = null
                        viewModel.limpiarError()
                    }
                ) { Text("Cancelar") }
            }
        )
    }

    // CONSULTAR HISTORIAL DEL PEDIDO (ROOM + FLOW)
    pedidoParaVerHistorial?.let { pedido ->
        DialogoHistorialPedido(
            pedido = pedido,
            viewModel = viewModel,
            onCerrar = { pedidoParaVerHistorial = null }
        )
    }

    // CONFIRMACIÓN ANTES DE MODIFICAR EL ESTADO
    pedidoParaCambiarEstado?.let { pedido ->
        val nuevoEstado = when (pedido.estado) {
            EstadoPedido.EN_PREPARACION -> EstadoPedido.EN_CAMINO
            EstadoPedido.EN_CAMINO -> EstadoPedido.ENTREGADO
            EstadoPedido.ENTREGADO -> null
        }

        if (nuevoEstado != null) {
            AlertDialog(
                onDismissRequest = {
                    if (!viewModel.procesando) {
                        pedidoParaCambiarEstado = null
                        viewModel.limpiarError()
                    }
                },
                title = { Text("Confirmar cambio de estado") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "¿Cambiar el pedido #${pedido.id} de " +
                                    "${pedido.estado.descripcion} a ${nuevoEstado.descripcion}?"
                        )
                        viewModel.mensajeError?.let { error ->
                            Text(
                                error,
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
                                val actualizado = viewModel.cambiarEstado(
                                    pedidoId = pedido.id,
                                    nuevoEstado = nuevoEstado,
                                    responsable = "Personal",
                                    observaciones = "Cambio desde gestión de pedidos"
                                )
                                if (actualizado) {
                                    // Solo notificamos cambios confirmados y guardados en Room.
                                    onEstadoActualizado(pedido, nuevoEstado)
                                    pedidoParaCambiarEstado = null
                                }
                            }
                        }
                    ) {
                        Text(if (viewModel.procesando) "Actualizando..." else "Confirmar")
                    }
                },
                dismissButton = {
                    TextButton(
                        enabled = !viewModel.procesando,
                        onClick = {
                            pedidoParaCambiarEstado = null
                            viewModel.limpiarError()
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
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

                // TIPO DE PIZZA: SOLO OPCIONES DEL CATÁLOGO
                SelectorTipoPizza(
                    seleccion = tipoPizza,
                    habilitado = !procesando,
                    alSeleccionar = { tipoPizza = it }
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


// EDICIÓN DE PEDIDOS: SE CONSERVAN CLIENTE, REPARTIDOR Y ESTADO
@Composable
private fun DialogoEditarPedido(
    pedido: Pedido,
    nombreCliente: String,
    procesando: Boolean,
    mensajeError: String?,
    onCancelar: () -> Unit,
    onGuardar: (String, String, String, Int, String) -> Unit
) {
    var tipoPizza by remember(pedido.id) { mutableStateOf(pedido.tipoPizza) }
    var ingredientes by remember(pedido.id) { mutableStateOf(pedido.ingredientes) }
    var tamano by remember(pedido.id) { mutableStateOf(pedido.tamano) }
    var cantidad by remember(pedido.id) { mutableStateOf(pedido.cantidad.toString()) }
    var preferenciasEntrega by remember(pedido.id) {
        mutableStateOf(pedido.preferenciasEntrega)
    }
    var mostrarTamanos by remember(pedido.id) { mutableStateOf(false) }
    var errorFormulario by remember(pedido.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!procesando) onCancelar() },
        title = { Text("Editar pedido #${pedido.id}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Cliente: $nombreCliente")
                Text(
                    "Estado: ${pedido.estado.descripcion}",
                    style = MaterialTheme.typography.labelLarge
                )

                // EL MISMO CATÁLOGO TAMBIÉN SE USA AL EDITAR
                SelectorTipoPizza(
                    seleccion = tipoPizza,
                    habilitado = !procesando,
                    alSeleccionar = { pizza ->
                        tipoPizza = pizza
                        errorFormulario = null
                    }
                )

                OutlinedTextField(
                    value = ingredientes,
                    onValueChange = { ingredientes = it },
                    label = { Text("Ingredientes o modificaciones") },
                    enabled = !procesando,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Tamaño", style = MaterialTheme.typography.labelLarge)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { mostrarTamanos = true },
                        enabled = !procesando,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(tamano) }

                    DropdownMenu(
                        expanded = mostrarTamanos,
                        onDismissRequest = { mostrarTamanos = false }
                    ) {
                        listOf("Personal", "Mediana", "Familiar").forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion) },
                                onClick = {
                                    tamano = opcion
                                    mostrarTamanos = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = cantidad,
                    onValueChange = {
                        cantidad = it
                        errorFormulario = null
                    },
                    label = { Text("Cantidad") },
                    enabled = !procesando,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                OutlinedTextField(
                    value = preferenciasEntrega,
                    onValueChange = { preferenciasEntrega = it },
                    label = { Text("Preferencias de entrega") },
                    enabled = !procesando,
                    modifier = Modifier.fillMaxWidth()
                )

                errorFormulario?.let { error ->
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
                mensajeError?.let { error ->
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !procesando,
                onClick = {
                    val unidades = cantidad.toIntOrNull()
                    when {
                        tipoPizza.isBlank() -> {
                            errorFormulario = "Debes indicar el tipo de pizza"
                        }
                        unidades == null || unidades <= 0 -> {
                            errorFormulario = "La cantidad debe ser mayor que cero"
                        }
                        else -> {
                            errorFormulario = null
                            onGuardar(
                                tipoPizza,
                                ingredientes,
                                tamano,
                                unidades,
                                preferenciasEntrega
                            )
                        }
                    }
                }
            ) { Text(if (procesando) "Guardando..." else "Guardar cambios") }
        },
        dismissButton = {
            TextButton(enabled = !procesando, onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}

// HISTORIAL DE UN PEDIDO, ORDENADO DEL CAMBIO MÁS RECIENTE AL MÁS ANTIGUO
@Composable
private fun DialogoHistorialPedido(
    pedido: Pedido,
    viewModel: PedidosViewModel,
    onCerrar: () -> Unit
) {
    // Se conserva el mismo Flow mientras se consulta el mismo pedido.
    val flujoHistorial = remember(pedido.id, viewModel) {
        viewModel.observarHistorial(pedido.id)
    }

    val eventos by flujoHistorial.collectAsState(initial = emptyList())

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text("Historial del pedido #${pedido.id}")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Pizza: ${pedido.tipoPizza}",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (eventos.isEmpty()) {
                    Text("Aún no hay movimientos para mostrar.")
                } else {
                    // El DAO devuelve los movimientos más recientes primero.
                    eventos.forEach { evento ->
                        HorizontalDivider()

                        Text(
                            text = evento.estadoNuevo.descripcion,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleSmall
                        )

                        val fecha = remember(evento.fechaCambio) {
                            SimpleDateFormat(
                                "dd/MM/yyyy 'a las' HH:mm",
                                Locale.forLanguageTag("es-CL")
                            ).format(Date(evento.fechaCambio))
                        }
                        Text("Fecha: $fecha")

                        val estadoAnterior = evento.estadoAnterior?.descripcion
                            ?: "Inicio del pedido"
                        Text("Cambio: $estadoAnterior → ${evento.estadoNuevo.descripcion}")
                        Text("Responsable: ${evento.responsable}")

                        if (evento.observaciones.isNotBlank()) {
                            Text("Observaciones: ${evento.observaciones}")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) {
                Text("Cerrar")
            }
        }
    )
}
