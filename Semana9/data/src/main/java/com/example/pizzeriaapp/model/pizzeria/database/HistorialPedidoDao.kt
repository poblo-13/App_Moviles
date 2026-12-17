
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialPedidoDao {

    // Observar el historial de un pedido.
    @Query(
        """
        SELECT * FROM historial_pedidos
        WHERE pedidoId = :pedidoId
        ORDER BY fechaCambio DESC, id DESC
        """
    )
    fun observarHistorial(
        pedidoId: Int
    ): Flow<List<HistorialPedidoEntity>>

    // Registrar un nuevo evento en el historial.
    @Insert
    suspend fun insertar(
        evento: HistorialPedidoEntity
    ): Long

    // Consultar el historial de un pedido una sola vez.
    @Query(
        """
        SELECT * FROM historial_pedidos
        WHERE pedidoId = :pedidoId
        ORDER BY fechaCambio ASC, id ASC
        """
    )
    suspend fun obtenerHistorial(
        pedidoId: Int
    ): List<HistorialPedidoEntity>

    // Obtener el último evento registrado.
    @Query(
        """
        SELECT * FROM historial_pedidos
        WHERE pedidoId = :pedidoId
        ORDER BY fechaCambio DESC, id DESC
        LIMIT 1
        """
    )
    suspend fun obtenerUltimoEvento(
        pedidoId: Int
    ): HistorialPedidoEntity?

    // Consultar el historial de un pedido perteneciente al cliente.
    @Query(
        """
        SELECT h.* FROM historial_pedidos AS h
        INNER JOIN pedidos AS p
            ON p.id = h.pedidoId
        WHERE h.pedidoId = :pedidoId
          AND p.clienteId = :clienteId
        ORDER BY h.fechaCambio DESC, h.id DESC
        """
    )
    fun observarHistorialCliente(
        pedidoId: Int,
        clienteId: Int
    ): Flow<List<HistorialPedidoEntity>>

}
