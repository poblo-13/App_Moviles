
package com.example.pizzeriaapp.model.pizzeria

data class Repartidor(
    val id: Int,
    val nombre: String,
    val telefono: String,
    val disponible: Boolean = true
)
