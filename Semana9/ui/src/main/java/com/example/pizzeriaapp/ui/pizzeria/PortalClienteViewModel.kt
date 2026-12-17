package com.example.pizzeriaapp.ui.pizzeria

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.pizzeria.HistorialPedido
import com.example.pizzeriaapp.model.pizzeria.Pedido
import com.example.pizzeriaapp.model.pizzeria.RepositorioPedidosRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioPromocionesRoom
import com.example.pizzeriaapp.model.pizzeria.database.PromocionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class PortalClienteViewModel(
    private val clienteId: Int,
    private val repositorioPedidos: RepositorioPedidosRoom,
    private val repositorioPromociones: RepositorioPromocionesRoom
) : ViewModel() {

    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var promociones by mutableStateOf<List<PromocionEntity>>(emptyList())
        private set

    var mensajeErrorPromociones by mutableStateOf<String?>(null)
        private set

    var cargandoPromociones by mutableStateOf(true)
        private set

    init {
        require(clienteId > 0) {
            "El cliente debe estar vinculado a una cuenta"
        }
        cargarPedidos()
        cargarPromociones()
    }

    private fun cargarPedidos() {
        viewModelScope.launch {
            repositorioPedidos.observarPedidosCliente(clienteId)
                .catch {
                    mensajeError = "No se pudieron cargar tus pedidos"
                }
                .collect { registros ->
                    pedidos = registros
                    mensajeError = null
                }
        }
    }

    private fun cargarPromociones() {
        viewModelScope.launch {
            repositorioPromociones.observarActivas()
                .catch {
                    mensajeErrorPromociones = "No se pudieron cargar las promociones."
                    cargandoPromociones = false
                }
                .collect { registros ->
                    promociones = registros
                    mensajeErrorPromociones = null
                    cargandoPromociones = false
                }
        }
    }

    // Consulta filtrada por el cliente vinculado a la cuenta.
    fun observarHistorial(pedidoId: Int): Flow<List<HistorialPedido>> {
        return repositorioPedidos.observarHistorialCliente(
            pedidoId = pedidoId,
            clienteId = clienteId
        )
    }
}
