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
import com.example.pizzeriaapp.model.pizzeria.Pedido
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PantallaPortalCliente(
    viewModel: PortalClienteViewModel
) {
    var pedidoParaVerHistorial by remember {
        mutableStateOf<Pedido?>(null)
    }

    // Una sola lista desplazable para pedidos y promociones.
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "titulo_pedidos") {
            Text(
                text = "Mis pedidos",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        viewModel.mensajeError?.let { error ->
            item(key = "error_pedidos") {
                Text(error, color = MaterialTheme.colorScheme.error)
            }
        }

        if (viewModel.pedidos.isEmpty()) {
            item(key = "sin_pedidos") {
                Text("Aún no tienes pedidos registrados.")
            }
        } else {
            items(
                items = viewModel.pedidos,
                key = { pedido -> "pedido_${pedido.id}" }
            ) { pedido ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Pedido #${pedido.id}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Pizza: ${pedido.tipoPizza}")
                        Text("Tamaño: ${pedido.tamano}")
                        Text("Cantidad: ${pedido.cantidad}")
                        HorizontalDivider()
                        Text(
                            text = "Estado: ${pedido.estado.descripcion}",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                        OutlinedButton(
                            onClick = { pedidoParaVerHistorial = pedido }
                        ) {
                            Text("Ver historial")
                        }
                    }
                }
            }
        }

        item(key = "titulo_promociones") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Text(
                    text = "Promociones disponibles",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        viewModel.mensajeErrorPromociones?.let { error ->
            item(key = "error_promociones") {
                Text(error, color = MaterialTheme.colorScheme.error)
            }
        }

        if (viewModel.cargandoPromociones) {
            item(key = "cargando_promociones") {
                Text("Cargando promociones...")
            }
        } else if (viewModel.promociones.isEmpty() &&
            viewModel.mensajeErrorPromociones == null
        ) {
            item(key = "sin_promociones") {
                Text("Por ahora no hay promociones disponibles.")
            }
        } else {
            items(
                items = viewModel.promociones,
                key = { promocion -> "promocion_${promocion.id}" }
            ) { promocion ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = promocion.titulo,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(promocion.descripcion)
                        HorizontalDivider()
                        Text(
                            text = "Descuento: ${promocion.descuentoPorcentaje} %",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }

    // Consultar el historial solamente del pedido seleccionado.
    // El ViewModel utiliza el clienteId de la sesión para filtrar en Room.
    pedidoParaVerHistorial?.let { pedido ->
        val historial by remember(viewModel, pedido.id) {
            viewModel.observarHistorial(pedido.id)
        }.collectAsState(initial = emptyList())

        AlertDialog(
            onDismissRequest = { pedidoParaVerHistorial = null },
            title = { Text("Historial del pedido #${pedido.id}") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Pizza: ${pedido.tipoPizza}")
                    HorizontalDivider()

                    if (historial.isEmpty()) {
                        Text("No hay eventos registrados para este pedido.")
                    } else {
                        historial.forEachIndexed { indice, evento ->
                            Text(
                                text = evento.estadoNuevo.descripcion,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleSmall
                            )

                            val fecha = SimpleDateFormat(
                                "dd/MM/yyyy 'a las' HH:mm",
                                Locale.forLanguageTag("es-CL")
                            ).format(Date(evento.fechaCambio))

                            Text("Fecha: $fecha")
                            Text(
                                "Cambio: ${evento.estadoAnterior?.descripcion ?: "Inicio"} " +
                                        "→ ${evento.estadoNuevo.descripcion}"
                            )
                            Text("Responsable: ${evento.responsable}")

                            if (evento.observaciones.isNotBlank()) {
                                Text("Observaciones: ${evento.observaciones}")
                            }

                            if (indice < historial.lastIndex) {
                                HorizontalDivider()
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pedidoParaVerHistorial = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}
