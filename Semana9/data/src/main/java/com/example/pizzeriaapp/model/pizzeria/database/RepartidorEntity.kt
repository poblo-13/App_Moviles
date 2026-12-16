
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "repartidores")
data class RepartidorEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val nombre: String,
    val telefono: String,
    val disponible: Boolean = true
)
