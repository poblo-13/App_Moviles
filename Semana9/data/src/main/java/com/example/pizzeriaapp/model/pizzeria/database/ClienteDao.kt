
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {

    // Consultar clientes y observar cambios
    @Query("SELECT * FROM clientes ORDER BY nombre COLLATE NOCASE ASC")
    fun observarClientes(): Flow<List<ClienteEntity>>

    // Buscar un cliente por su ID
    @Query("SELECT * FROM clientes WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): ClienteEntity?

    // Registrar un nuevo cliente
    @Insert
    suspend fun insertar(cliente: ClienteEntity): Long

    // Actualizar un cliente existente
    @Update
    suspend fun actualizar(cliente: ClienteEntity): Int

    // Eliminar un cliente
    @Delete
    suspend fun eliminar(cliente: ClienteEntity): Int

    // Buscar clientes por nombre o teléfono
    @Query(
        """
        SELECT * FROM clientes
        WHERE nombre LIKE '%' || :texto || '%'
           OR telefono LIKE '%' || :texto || '%'
        ORDER BY nombre COLLATE NOCASE ASC
        """
    )
    fun buscarClientes(texto: String): Flow<List<ClienteEntity>>
}
