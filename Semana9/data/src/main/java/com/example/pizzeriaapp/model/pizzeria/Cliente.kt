
package com.example.pizzeriaapp.model.pizzeria

data class Cliente(
    val id: Int,
    val nombre: String,
    val telefono: String,
    val direccion: String,
    val preferenciasCompra: String = ""
)
