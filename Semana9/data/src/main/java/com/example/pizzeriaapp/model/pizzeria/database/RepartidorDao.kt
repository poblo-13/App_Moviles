
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RepartidorDao {

    // Observar todos los repartidores.
    @Query(
        "SELECT * FROM repartidores ORDER BY nombre COLLATE NOCASE ASC"
    )
    fun observarRepartidores(): Flow<List<RepartidorEntity>>

    // Buscar un repartidor por ID.
    @Query(
        "SELECT * FROM repartidores WHERE id = :id LIMIT 1"
    )
    suspend fun obtenerPorId(id: Int): RepartidorEntity?

    // Registrar un repartidor.
    @Insert
    suspend fun insertar(repartidor: RepartidorEntity): Long

    // Actualizar sus datos o disponibilidad.
    @Update
    suspend fun actualizar(repartidor: RepartidorEntity): Int

    // Eliminar un repartidor.
    @Delete
    suspend fun eliminar(repartidor: RepartidorEntity): Int

    // Consultar repartidores disponibles.
    @Query(
        """
        SELECT * FROM repartidores
        WHERE disponible = 1
        ORDER BY nombre COLLATE NOCASE ASC
        """
    )
    fun observarDisponibles(): Flow<List<RepartidorEntity>>

    // Contar los pedidos asociados a un repartidor.
    @Query(
        """
        SELECT COUNT(*)
        FROM pedidos
        WHERE repartidorId = :repartidorId
        """
    )
    suspend fun contarPedidosAsignados(
        repartidorId: Int
    ): Int
}
