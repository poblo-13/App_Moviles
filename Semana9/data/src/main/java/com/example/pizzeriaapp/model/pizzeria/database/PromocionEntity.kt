
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "promociones")
data class PromocionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val titulo: String,

    val descripcion: String,

    val descuentoPorcentaje: Int,

    val activa: Boolean = true,

    val fechaCreacion: Long = System.currentTimeMillis()
)
