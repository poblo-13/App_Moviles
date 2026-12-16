
package com.example.pizzeriaapp.model.pizzeria

class RepositorioClientes {

    private val clientes = mutableListOf<Cliente>()
    private var siguienteId = 1

    // CREATE: Registrar un cliente
    fun agregarCliente(
        nombre: String,
        telefono: String,
        direccion: String,
        preferenciasCompra: String = ""
    ): Cliente {
        require(nombre.isNotBlank()) {
            "El nombre es obligatorio"
        }
        require(telefono.isNotBlank()) {
            "El teléfono es obligatorio"
        }
        require(direccion.isNotBlank()) {
            "La dirección es obligatoria"
        }

        val cliente = Cliente(
            id = siguienteId++,
            nombre = nombre.trim(),
            telefono = telefono.trim(),
            direccion = direccion.trim(),
            preferenciasCompra = preferenciasCompra.trim()
        )

        clientes.add(cliente)
        return cliente
    }

    // READ: Listar clientes
    fun obtenerClientes(): List<Cliente> {
        return clientes.sortedBy { it.nombre.lowercase() }
    }

    // READ: Consultar un cliente por su ID
    fun obtenerCliente(id: Int): Cliente? {
        return clientes.find { it.id == id }
    }

    // UPDATE: Actualizar un cliente
    fun actualizarCliente(cliente: Cliente): Boolean {
        val indice = clientes.indexOfFirst {
            it.id == cliente.id
        }

        if (indice == -1) return false

        require(cliente.nombre.isNotBlank()) {
            "El nombre es obligatorio"
        }
        require(cliente.telefono.isNotBlank()) {
            "El teléfono es obligatorio"
        }
        require(cliente.direccion.isNotBlank()) {
            "La dirección es obligatoria"
        }

        clientes[indice] = cliente.copy(
            nombre = cliente.nombre.trim(),
            telefono = cliente.telefono.trim(),
            direccion = cliente.direccion.trim(),
            preferenciasCompra = cliente.preferenciasCompra.trim()
        )

        return true
    }

    // DELETE: Eliminar un cliente
    fun eliminarCliente(id: Int): Boolean {
        return clientes.removeAll { it.id == id }
    }

    // SEARCH: Buscar clientes
    fun buscarClientes(texto: String): List<Cliente> {
        return obtenerClientes().filter {
            it.nombre.contains(texto, ignoreCase = true) ||
                    it.telefono.contains(texto, ignoreCase = true)
        }
    }
}
