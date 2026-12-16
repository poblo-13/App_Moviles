
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clientes")
data class ClienteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val nombre: String,
    val telefono: String,
    val direccion: String,
    val preferenciasCompra: String = ""
)
