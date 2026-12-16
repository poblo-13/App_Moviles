
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UsuarioDao {

    // REGISTRAR UN NUEVO USUARIO
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarUsuario(
        usuario: UsuarioEntity
    ): Long

    // BUSCAR USUARIO POR CORREO
    @Query(
        """
        SELECT * FROM usuarios
        WHERE correo = :correo
        LIMIT 1
        """
    )
    suspend fun obtenerPorCorreo(
        correo: String
    ): UsuarioEntity?

    // BUSCAR USUARIO POR ID
    @Query(
        """
        SELECT * FROM usuarios
        WHERE id = :usuarioId
        LIMIT 1
        """
    )
    suspend fun obtenerPorId(
        usuarioId: Int
    ): UsuarioEntity?

    // CONTAR USUARIOS REGISTRADOS
    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contarUsuarios(): Int

    // ACTUALIZAR CONTRASEÑA Y CÓDIGO DE RECUPERACIÓN
    @Query(
        """
        UPDATE usuarios
        SET contrasenaHash = :contrasenaHash,
            contrasenaSalt = :contrasenaSalt,
            recuperacionHash = :recuperacionHash,
            recuperacionSalt = :recuperacionSalt
        WHERE id = :usuarioId
        """
    )
    suspend fun actualizarCredenciales(
        usuarioId: Int,
        contrasenaHash: String,
        contrasenaSalt: String,
        recuperacionHash: String,
        recuperacionSalt: String
    ): Int
}
