
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pedidos",
    foreignKeys = [
        ForeignKey(
            entity = ClienteEntity::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("clienteId")]
)
data class PedidoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val clienteId: Int,
    val tipoPizza: String,
    val ingredientes: String,
    val tamano: String,
    val cantidad: Int = 1,
    val preferenciasEntrega: String = "",
    val repartidorId: Int? = null,
    val estado: String = "EN_PREPARACION",
    val fechaCreacion: Long = System.currentTimeMillis(),
    val fechaActualizacion: Long = fechaCreacion
)
