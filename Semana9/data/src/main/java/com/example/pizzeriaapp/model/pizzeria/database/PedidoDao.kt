package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {

    // READ: observar todos los pedidos.
    @Query(
        "SELECT * FROM pedidos ORDER BY fechaCreacion DESC"
    )
    fun observarPedidos(): Flow<List<PedidoEntity>>

    // READ: consultar un pedido por ID.
    @Query(
        "SELECT * FROM pedidos WHERE id = :id LIMIT 1"
    )
    suspend fun obtenerPorId(id: Int): PedidoEntity?

    // CREATE: registrar un nuevo pedido.
    @Insert
    suspend fun insertar(pedido: PedidoEntity): Long

    // UPDATE: modificar un pedido existente.
    @Update
    suspend fun actualizar(pedido: PedidoEntity): Int

    // DELETE: eliminar un pedido.
    @Delete
    suspend fun eliminar(pedido: PedidoEntity): Int

    // Consultar los pedidos de un cliente.
    @Query(
        """
        SELECT * FROM pedidos
        WHERE clienteId = :clienteId
        ORDER BY fechaCreacion DESC
        """
    )
    fun observarPedidosCliente(
        clienteId: Int
    ): Flow<List<PedidoEntity>>

    // Filtrar los pedidos según su estado.
    @Query(
        """
        SELECT * FROM pedidos
        WHERE estado = :estado
        ORDER BY fechaCreacion DESC
        """
    )
    fun observarPedidosPorEstado(
        estado: String
    ): Flow<List<PedidoEntity>>
}