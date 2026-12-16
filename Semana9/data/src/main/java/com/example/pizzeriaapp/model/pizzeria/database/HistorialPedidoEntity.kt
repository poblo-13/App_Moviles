
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "historial_pedidos",
    foreignKeys = [
        ForeignKey(
            entity = PedidoEntity::class,
            parentColumns = ["id"],
            childColumns = ["pedidoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("pedidoId")]
)
data class HistorialPedidoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val pedidoId: Int,

    val estadoAnterior: String? = null,

    val estadoNuevo: String,

    val fechaCambio: Long = System.currentTimeMillis(),

    val responsable: String = "Sistema",

    val observaciones: String = ""
)
