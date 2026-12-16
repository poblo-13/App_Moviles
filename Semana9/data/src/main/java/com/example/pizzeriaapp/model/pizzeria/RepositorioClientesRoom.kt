
package com.example.pizzeriaapp.model.pizzeria

import com.example.pizzeriaapp.model.pizzeria.database.ClienteDao
import com.example.pizzeriaapp.model.pizzeria.database.ClienteEntity
import com.example.pizzeriaapp.utils.Validaciones
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RepositorioClientesRoom(
    private val dao: ClienteDao
) {

    // Observar los clientes almacenados en Room.
    fun observarClientes(): Flow<List<Cliente>> {
        return dao.observarClientes().map { registros ->
            registros.map { it.aCliente() }
        }
    }

    // Registrar un nuevo cliente.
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

    // Actualizar un cliente existente.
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

    // Consultar un cliente por ID.
    suspend fun obtenerCliente(id: Int): Cliente? {
        return dao.obtenerPorId(id)?.aCliente()
    }

    // Validaciones centralizadas.
    private fun validarDatos(
        nombre: String,
        telefono: String,
        direccion: String
    ) {

        require(Validaciones.nombreValido(nombre)) {
            "El nombre debe tener al menos 2 caracteres"
        }

        require(Validaciones.telefonoValido(telefono)) {
            "Ingresa un teléfono chileno válido de 9 dígitos o con +56"
        }

        require(Validaciones.direccionValida(direccion)) {
            "La dirección debe tener al menos 5 caracteres"
        }
    }

    // Convertir una entidad Room al modelo Cliente.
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
