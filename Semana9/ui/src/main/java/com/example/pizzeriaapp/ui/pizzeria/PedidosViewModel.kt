
package com.example.pizzeriaapp.ui.pizzeria

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.pizzeria.Cliente
import com.example.pizzeriaapp.model.pizzeria.EstadoPedido
import com.example.pizzeriaapp.model.pizzeria.HistorialPedido
import com.example.pizzeriaapp.model.pizzeria.Pedido
import com.example.pizzeriaapp.model.pizzeria.Repartidor
import com.example.pizzeriaapp.model.pizzeria.RepositorioClientesRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioPedidosRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioRepartidoresRoom
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class PedidosViewModel(
    private val repositorioPedidos: RepositorioPedidosRoom,
    private val repositorioClientes: RepositorioClientesRoom,
    private val repositorioRepartidores: RepositorioRepartidoresRoom
) : ViewModel() {

    private val _pedidos = mutableStateListOf<Pedido>()
    private val _clientes = mutableStateListOf<Cliente>()
    private val _repartidores = mutableStateListOf<Repartidor>()

    val pedidos: List<Pedido>
        get() = _pedidos

    val clientes: List<Cliente>
        get() = _clientes

    val repartidores: List<Repartidor>
        get() = _repartidores

    var busqueda by mutableStateOf("")
        private set

    var filtroEstado by mutableStateOf<EstadoPedido?>(null)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var procesando by mutableStateOf(false)
        private set

    init {
        cargarPedidos()
        cargarClientes()
        cargarRepartidores()
    }

    // CARGAR PEDIDOS DESDE ROOM
    private fun cargarPedidos() {
        viewModelScope.launch {
            repositorioPedidos.observarPedidos()
                .catch {
                    mensajeError = "No se pudieron cargar los pedidos"
                }
                .collect { registros ->
                    _pedidos.clear()
                    _pedidos.addAll(registros)
                }
        }
    }

    // CARGAR CLIENTES DISPONIBLES
    private fun cargarClientes() {
        viewModelScope.launch {
            repositorioClientes.observarClientes()
                .catch {
                    mensajeError = "No se pudieron cargar los clientes"
                }
                .collect { registros ->
                    _clientes.clear()
                    _clientes.addAll(registros)
                }
        }
    }

    // CARGAR REPARTIDORES
    private fun cargarRepartidores() {
        viewModelScope.launch {
            repositorioRepartidores.observarRepartidores()
                .catch {
                    mensajeError = "No se pudieron cargar los repartidores"
                }
                .collect { registros ->
                    _repartidores.clear()
                    _repartidores.addAll(registros)
                }
        }
    }

    // BÚSQUEDA Y FILTRADO
    val pedidosFiltrados: List<Pedido>
        get() = _pedidos.filter { pedido ->

            val nombreCliente = _clientes
                .firstOrNull { it.id == pedido.clienteId }
                ?.nombre.orEmpty()

            val coincideBusqueda =
                busqueda.isBlank() ||
                        nombreCliente.contains(busqueda, ignoreCase = true) ||
                        pedido.tipoPizza.contains(busqueda, ignoreCase = true) ||
                        pedido.id.toString() == busqueda.trim()

            val coincideEstado =
                filtroEstado == null ||
                        pedido.estado == filtroEstado

            coincideBusqueda && coincideEstado
        }

    fun actualizarBusqueda(texto: String) {
        busqueda = texto
    }

    fun actualizarFiltro(estado: EstadoPedido?) {
        filtroEstado = estado
    }

    fun obtenerNombreCliente(clienteId: Int): String {
        return _clientes.firstOrNull {
            it.id == clienteId
        }?.nombre ?: "Cliente no encontrado"
    }

    fun obtenerNombreRepartidor(repartidorId: Int?): String {
        if (repartidorId == null) return "Sin asignar"

        return _repartidores.firstOrNull {
            it.id == repartidorId
        }?.nombre ?: "Repartidor no encontrado"
    }

    // CREAR PEDIDO
    suspend fun crearPedido(
        clienteId: Int,
        tipoPizza: String,
        ingredientes: String,
        tamano: String,
        cantidad: Int,
        preferenciasEntrega: String
    ): Boolean {

        return ejecutarOperacion("No se pudo crear el pedido") {
            repositorioPedidos.crearPedido(
                clienteId = clienteId,
                tipoPizza = tipoPizza,
                ingredientes = ingredientes,
                tamano = tamano,
                cantidad = cantidad,
                preferenciasEntrega = preferenciasEntrega
            ) > 0
        }
    }

    // EDITAR DETALLES DEL PEDIDO
    suspend fun actualizarPedido(
        pedidoId: Int,
        tipoPizza: String,
        ingredientes: String,
        tamano: String,
        cantidad: Int,
        preferenciasEntrega: String
    ): Boolean {

        return ejecutarOperacion("No se pudo actualizar el pedido") {
            repositorioPedidos.actualizarDetalles(
                pedidoId = pedidoId,
                tipoPizza = tipoPizza,
                ingredientes = ingredientes,
                tamano = tamano,
                cantidad = cantidad,
                preferenciasEntrega = preferenciasEntrega
            )
        }
    }

    // ASIGNAR REPARTIDOR
    suspend fun asignarRepartidor(
        pedidoId: Int,
        repartidorId: Int
    ): Boolean {

        return ejecutarOperacion("No se pudo asignar el repartidor") {
            repositorioPedidos.asignarRepartidor(
                pedidoId = pedidoId,
                repartidorId = repartidorId
            )
        }
    }

    // CAMBIAR ESTADO DEL PEDIDO
    suspend fun cambiarEstado(
        pedidoId: Int,
        nuevoEstado: EstadoPedido,
        responsable: String = "Personal",
        observaciones: String = ""
    ): Boolean {

        return ejecutarOperacion("No se pudo cambiar el estado") {
            repositorioPedidos.cambiarEstado(
                pedidoId = pedidoId,
                nuevoEstado = nuevoEstado,
                responsable = responsable,
                observaciones = observaciones
            )
        }
    }

    // ELIMINAR PEDIDO
    suspend fun eliminarPedido(pedidoId: Int): Boolean {

        return ejecutarOperacion("No se pudo eliminar el pedido") {
            repositorioPedidos.eliminarPedido(pedidoId)
        }
    }

    // REGISTRAR REPARTIDOR

    // REGISTRAR REPARTIDOR
    suspend fun agregarRepartidor(
        nombre: String,
        telefono: String,
        disponible: Boolean = true
    ): Boolean {

        return ejecutarOperacion(
            "No se pudo registrar el repartidor"
        ) {
            repositorioRepartidores.agregarRepartidor(
                nombre = nombre,
                telefono = telefono,
                disponible = disponible
            ) > 0
        }
    }


    // ACTUALIZAR DATOS Y DISPONIBILIDAD
    suspend fun actualizarRepartidor(
        repartidor: Repartidor
    ): Boolean {

        return ejecutarOperacion(
            "No se pudo actualizar el repartidor"
        ) {
            repositorioRepartidores.actualizarRepartidor(
                repartidor
            )
        }
    }

    // ELIMINAR REPARTIDOR
    suspend fun eliminarRepartidor(
        repartidorId: Int
    ): Boolean {

        return ejecutarOperacion(
            "No se pudo eliminar el repartidor"
        ) {
            repositorioRepartidores.eliminarRepartidor(
                repartidorId
            )
        }
    }


    // OBSERVAR EL HISTORIAL DE UN PEDIDO
    fun observarHistorial(
        pedidoId: Int
    ): Flow<List<HistorialPedido>> {
        return repositorioPedidos.observarHistorial(pedidoId)
    }

    // MANEJO CENTRALIZADO DE ERRORES
    private suspend fun ejecutarOperacion(
        errorPredeterminado: String,
        operacion: suspend () -> Boolean
    ): Boolean {

        if (procesando) return false

        procesando = true
        mensajeError = null

        return try {

            val resultado = operacion()

            if (!resultado) {
                mensajeError = errorPredeterminado
            }

            resultado

        } catch (error: CancellationException) {
            throw error

        } catch (error: IllegalArgumentException) {
            mensajeError = error.message ?: "Datos inválidos"
            false

        } catch (error: Exception) {
            mensajeError = errorPredeterminado
            false

        } finally {
            procesando = false
        }
    }

    fun limpiarError() {
        mensajeError = null
    }
}
