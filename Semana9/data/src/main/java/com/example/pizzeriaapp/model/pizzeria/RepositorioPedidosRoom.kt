
package com.example.pizzeriaapp.model.pizzeria

import androidx.room.withTransaction
import com.example.pizzeriaapp.model.pizzeria.database.HistorialPedidoEntity
import com.example.pizzeriaapp.model.pizzeria.database.PedidoEntity
import com.example.pizzeriaapp.model.pizzeria.database.PizzeriaDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RepositorioPedidosRoom(
    private val database: PizzeriaDatabase
) {

    private val pedidoDao = database.pedidoDao()
    private val historialDao = database.historialPedidoDao()
    private val clienteDao = database.clienteDao()
    private val repartidorDao = database.repartidorDao()

    // Consultar todos los pedidos.
    fun observarPedidos(): Flow<List<Pedido>> {
        return pedidoDao.observarPedidos().map { registros ->
            registros.map { it.aPedido() }
        }
    }

    // Consultar pedidos de un cliente.
    fun observarPedidosCliente(clienteId: Int): Flow<List<Pedido>> {
        return pedidoDao.observarPedidosCliente(clienteId)
            .map { registros ->
                registros.map { it.aPedido() }
            }
    }

    // Filtrar pedidos por estado.
    fun observarPedidosPorEstado(
        estado: EstadoPedido
    ): Flow<List<Pedido>> {
        return pedidoDao.observarPedidosPorEstado(estado.name)
            .map { registros ->
                registros.map { it.aPedido() }
            }
    }

    // Consultar un pedido específico.
    suspend fun obtenerPedido(id: Int): Pedido? {
        return pedidoDao.obtenerPorId(id)?.aPedido()
    }

    // Crear pedido y registrar su primer evento.
    suspend fun crearPedido(
        clienteId: Int,
        tipoPizza: String,
        ingredientes: String,
        tamano: String,
        cantidad: Int,
        preferenciasEntrega: String = ""
    ): Long {

        validarDetalles(tipoPizza, tamano, cantidad)

        return database.withTransaction {

            require(clienteDao.obtenerPorId(clienteId) != null) {
                "El cliente seleccionado no existe"
            }

            val fecha = System.currentTimeMillis()

            val pedido = PedidoEntity(
                clienteId = clienteId,
                tipoPizza = tipoPizza.trim(),
                ingredientes = ingredientes.trim(),
                tamano = tamano.trim(),
                cantidad = cantidad,
                preferenciasEntrega = preferenciasEntrega.trim(),
                estado = EstadoPedido.EN_PREPARACION.name,
                fechaCreacion = fecha,
                fechaActualizacion = fecha
            )

            val pedidoId = pedidoDao.insertar(pedido)

            historialDao.insertar(
                HistorialPedidoEntity(
                    pedidoId = pedidoId.toInt(),
                    estadoAnterior = null,
                    estadoNuevo = EstadoPedido.EN_PREPARACION.name,
                    fechaCambio = fecha,
                    responsable = "Sistema",
                    observaciones = "Pedido registrado"
                )
            )

            pedidoId
        }
    }

    // Editar datos del pedido sin alterar su estado.
    suspend fun actualizarDetalles(
        pedidoId: Int,
        tipoPizza: String,
        ingredientes: String,
        tamano: String,
        cantidad: Int,
        preferenciasEntrega: String
    ): Boolean {

        validarDetalles(tipoPizza, tamano, cantidad)

        return database.withTransaction {

            val actual = pedidoDao.obtenerPorId(pedidoId)
                ?: return@withTransaction false

            require(actual.estado != EstadoPedido.ENTREGADO.name) {
                "No se puede modificar un pedido entregado"
            }

            pedidoDao.actualizar(
                actual.copy(
                    tipoPizza = tipoPizza.trim(),
                    ingredientes = ingredientes.trim(),
                    tamano = tamano.trim(),
                    cantidad = cantidad,
                    preferenciasEntrega = preferenciasEntrega.trim(),
                    fechaActualizacion = System.currentTimeMillis()
                )
            ) > 0
        }
    }

    // Asignar un repartidor disponible.
    suspend fun asignarRepartidor(
        pedidoId: Int,
        repartidorId: Int
    ): Boolean {

        return database.withTransaction {

            val pedido = pedidoDao.obtenerPorId(pedidoId)
                ?: return@withTransaction false

            val repartidor = repartidorDao.obtenerPorId(repartidorId)
                ?: throw IllegalArgumentException(
                    "El repartidor seleccionado no existe"
                )

            require(repartidor.disponible) {
                "El repartidor no está disponible"
            }

            require(pedido.estado == EstadoPedido.EN_PREPARACION.name) {
                "Solo se puede asignar antes de iniciar la entrega"
            }

            pedidoDao.actualizar(
                pedido.copy(
                    repartidorId = repartidorId,
                    fechaActualizacion = System.currentTimeMillis()
                )
            ) > 0
        }
    }

    // Actualizar estado y registrar historial.
    suspend fun cambiarEstado(
        pedidoId: Int,
        nuevoEstado: EstadoPedido,
        responsable: String = "Sistema",
        observaciones: String = ""
    ): Boolean {

        return database.withTransaction {

            val actual = pedidoDao.obtenerPorId(pedidoId)
                ?: return@withTransaction false

            val estadoAnterior = EstadoPedido.valueOf(actual.estado)

            val cambioValido = when (estadoAnterior) {
                EstadoPedido.EN_PREPARACION ->
                    nuevoEstado == EstadoPedido.EN_CAMINO

                EstadoPedido.EN_CAMINO ->
                    nuevoEstado == EstadoPedido.ENTREGADO

                EstadoPedido.ENTREGADO -> false
            }

            require(cambioValido) {
                "El cambio de estado no está permitido"
            }

            if (nuevoEstado == EstadoPedido.EN_CAMINO) {
                require(actual.repartidorId != null) {
                    "Debes asignar un repartidor primero"
                }
            }

            val fecha = System.currentTimeMillis()

            val actualizado = pedidoDao.actualizar(
                actual.copy(
                    estado = nuevoEstado.name,
                    fechaActualizacion = fecha
                )
            )

            if (actualizado > 0) {

                historialDao.insertar(
                    HistorialPedidoEntity(
                        pedidoId = pedidoId,
                        estadoAnterior = estadoAnterior.name,
                        estadoNuevo = nuevoEstado.name,
                        fechaCambio = fecha,
                        responsable = responsable.trim()
                            .ifBlank { "Sistema" },
                        observaciones = observaciones.trim()
                    )
                )
            }

            actualizado > 0
        }
    }

    // Observar el historial del pedido.
    fun observarHistorial(
        pedidoId: Int
    ): Flow<List<HistorialPedido>> {

        return historialDao.observarHistorial(pedidoId)
            .map { registros ->
                registros.map { evento ->
                    HistorialPedido(
                        id = evento.id,
                        pedidoId = evento.pedidoId,
                        estadoAnterior = evento.estadoAnterior?.let {
                            EstadoPedido.valueOf(it)
                        },
                        estadoNuevo = EstadoPedido.valueOf(
                            evento.estadoNuevo
                        ),
                        fechaCambio = evento.fechaCambio,
                        responsable = evento.responsable,
                        observaciones = evento.observaciones
                    )
                }
            }
    }

    // Consultar el historial de un pedido del cliente.
    fun observarHistorialCliente(
        pedidoId: Int,
        clienteId: Int
    ): Flow<List<HistorialPedido>> {

        return historialDao.observarHistorialCliente(
            pedidoId = pedidoId,
            clienteId = clienteId
        ).map { registros ->

            registros.map { evento ->
                HistorialPedido(
                    id = evento.id,
                    pedidoId = evento.pedidoId,
                    estadoAnterior = evento.estadoAnterior?.let {
                        EstadoPedido.valueOf(it)
                    },
                    estadoNuevo = EstadoPedido.valueOf(
                        evento.estadoNuevo
                    ),
                    fechaCambio = evento.fechaCambio,
                    responsable = evento.responsable,
                    observaciones = evento.observaciones
                )
            }
        }
    }


    // Eliminar un pedido.
    suspend fun eliminarPedido(pedidoId: Int): Boolean {

        return database.withTransaction {

            val pedido = pedidoDao.obtenerPorId(pedidoId)
                ?: return@withTransaction false

            pedidoDao.eliminar(pedido) > 0
        }
    }

    private fun validarDetalles(
        tipoPizza: String,
        tamano: String,
        cantidad: Int
    ) {
        require(tipoPizza.isNotBlank()) {
            "Debes indicar el tipo de pizza"
        }

        require(tamano.isNotBlank()) {
            "Debes seleccionar un tamaño"
        }

        require(cantidad > 0) {
            "La cantidad debe ser mayor que cero"
        }
    }

    private fun PedidoEntity.aPedido(): Pedido {
        return Pedido(
            id = id,
            clienteId = clienteId,
            tipoPizza = tipoPizza,
            ingredientes = ingredientes,
            tamano = tamano,
            cantidad = cantidad,
            preferenciasEntrega = preferenciasEntrega,
            repartidorId = repartidorId,
            estado = EstadoPedido.valueOf(estado),
            fechaCreacion = fechaCreacion,
            fechaActualizacion = fechaActualizacion
        )
    }
}
