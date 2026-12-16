
package com.example.pizzeriaapp.model.pizzeria

// Estados del pedido según su avance.
enum class EstadoPedido(val descripcion: String) {
    EN_PREPARACION("En preparación"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado")
}

// Modelo principal de un pedido.
data class Pedido(
    val id: Int,
    val clienteId: Int,
    val tipoPizza: String,
    val ingredientes: String,
    val tamano: String,
    val cantidad: Int = 1,
    val preferenciasEntrega: String = "",
    val repartidorId: Int? = null,
    val estado: EstadoPedido = EstadoPedido.EN_PREPARACION,
    val fechaCreacion: Long = System.currentTimeMillis(),
    val fechaActualizacion: Long = fechaCreacion
)
