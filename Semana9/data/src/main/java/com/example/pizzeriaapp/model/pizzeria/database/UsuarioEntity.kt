
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuarios",
    indices = [
        Index(
            value = ["correo"],
            unique = true
        )
    ]
)
data class UsuarioEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val nombre: String,

    val correo: String,

    // Contraseña protegida mediante hash y salt.
    val contrasenaHash: String,

    val contrasenaSalt: String,

    // Código para recuperar la contraseña.
    val recuperacionHash: String,

    val recuperacionSalt: String,

    // ADMIN o CLIENTE.
    val rol: String = "CLIENTE",

    // Asociación opcional con un cliente registrado.
    val clienteId: Int? = null,

    val fechaRegistro: Long = System.currentTimeMillis()
)
