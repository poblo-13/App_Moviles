
package com.example.pizzeriaapp.model.pizzeria

data class HistorialPedido(
    val id: Int,
    val pedidoId: Int,
    val estadoAnterior: EstadoPedido?,
    val estadoNuevo: EstadoPedido,
    val fechaCambio: Long = System.currentTimeMillis(),
    val responsable: String = "Sistema",
    val observaciones: String = ""
)
