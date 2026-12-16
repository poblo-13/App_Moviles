
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RepartidorDao {

    // READ: observar todos los repartidores.
    @Query(
        "SELECT * FROM repartidores ORDER BY nombre COLLATE NOCASE ASC"
    )
    fun observarRepartidores(): Flow<List<RepartidorEntity>>

    // READ: consultar repartidor por ID.
    @Query(
        "SELECT * FROM repartidores WHERE id = :id LIMIT 1"
    )
    suspend fun obtenerPorId(id: Int): RepartidorEntity?

    // CREATE: registrar un nuevo repartidor.
    @Insert
    suspend fun insertar(repartidor: RepartidorEntity): Long

    // UPDATE: modificar los datos del repartidor.
    @Update
    suspend fun actualizar(repartidor: RepartidorEntity): Int

    // DELETE: eliminar un repartidor.
    @Delete
    suspend fun eliminar(repartidor: RepartidorEntity): Int

    // Filtrar repartidores disponibles.
    @Query(
        """
        SELECT * FROM repartidores
        WHERE disponible = 1
        ORDER BY nombre COLLATE NOCASE ASC
        """
    )
    fun observarDisponibles(): Flow<List<RepartidorEntity>>
}
