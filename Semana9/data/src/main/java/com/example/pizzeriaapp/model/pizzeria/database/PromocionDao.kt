
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PromocionDao {

    // Consultar todas las promociones para el administrador.
    @Query(
        """
        SELECT * FROM promociones
        ORDER BY fechaCreacion DESC, id DESC
        """
    )
    fun observarTodas(): Flow<List<PromocionEntity>>

    // Mostrar solamente las promociones activas al cliente.
    @Query(
        """
        SELECT * FROM promociones
        WHERE activa = 1
        ORDER BY fechaCreacion DESC, id DESC
        """
    )
    fun observarActivas(): Flow<List<PromocionEntity>>

    // Registrar una nueva promoción.
    @Insert
    suspend fun insertar(
        promocion: PromocionEntity
    ): Long

    // Activar o desactivar una promoción existente.
    @Query(
        """
        UPDATE promociones
        SET activa = :activa
        WHERE id = :promocionId
        """
    )
    suspend fun cambiarEstado(
        promocionId: Int,
        activa: Boolean
    ): Int
}
