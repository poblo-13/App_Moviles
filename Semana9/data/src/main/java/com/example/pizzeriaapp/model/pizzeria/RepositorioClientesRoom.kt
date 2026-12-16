
package com.example.pizzeriaapp.model.pizzeria

import com.example.pizzeriaapp.model.pizzeria.database.ClienteDao
import com.example.pizzeriaapp.model.pizzeria.database.ClienteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RepositorioClientesRoom(
    private val dao: ClienteDao
) {

    // Consultar clientes almacenados en Room.
    fun observarClientes(): Flow<List<Cliente>> {
        return dao.observarClientes().map { registros ->
            registros.map { it.aCliente() }
        }
    }

    // Registrar un cliente.
    suspend fun agregarCliente(
        nombre: String,
        telefono: String,
        direccion: String,
        preferenciasCompra: String = ""
    ): Long {

        validarDatos(nombre, telefono, direccion)

        return dao.insertar(
            ClienteEntity(
                nombre = nombre.trim(),
                telefono = telefono.trim(),
                direccion = direccion.trim(),
                preferenciasCompra = preferenciasCompra.trim()
            )
        )
    }

    // Actualizar los datos de un cliente.
    suspend fun actualizarCliente(
        cliente: Cliente
    ): Boolean {

        validarDatos(
            cliente.nombre,
            cliente.telefono,
            cliente.direccion
        )

        val existente = dao.obtenerPorId(cliente.id)
            ?: return false

        val actualizado = existente.copy(
            nombre = cliente.nombre.trim(),
            telefono = cliente.telefono.trim(),
            direccion = cliente.direccion.trim(),
            preferenciasCompra = cliente.preferenciasCompra.trim()
        )

        return dao.actualizar(actualizado) > 0
    }

    // Eliminar un cliente.
    suspend fun eliminarCliente(id: Int): Boolean {

        val cliente = dao.obtenerPorId(id)
            ?: return false

        return dao.eliminar(cliente) > 0
    }

    // Buscar clientes por nombre o teléfono.
    fun buscarClientes(texto: String): Flow<List<Cliente>> {
        return dao.buscarClientes(texto).map { registros ->
            registros.map { it.aCliente() }
        }
    }

    // Consultar un cliente específico.
    suspend fun obtenerCliente(id: Int): Cliente? {
        return dao.obtenerPorId(id)?.aCliente()
    }

    // Validación de campos obligatorios.
    private fun validarDatos(
        nombre: String,
        telefono: String,
        direccion: String
    ) {
        require(nombre.isNotBlank()) {
            "El nombre es obligatorio"
        }

        require(telefono.isNotBlank()) {
            "El teléfono es obligatorio"
        }

        require(direccion.isNotBlank()) {
            "La dirección es obligatoria"
        }
    }

    private fun ClienteEntity.aCliente(): Cliente {
        return Cliente(
            id = id,
            nombre = nombre,
            telefono = telefono,
            direccion = direccion,
            preferenciasCompra = preferenciasCompra
        )
    }
}
