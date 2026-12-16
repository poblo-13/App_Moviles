
package com.example.pizzeriaapp.model.pizzeria

import com.example.pizzeriaapp.model.pizzeria.database.RepartidorDao
import com.example.pizzeriaapp.model.pizzeria.database.RepartidorEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RepositorioRepartidoresRoom(
    private val dao: RepartidorDao
) {

    // Consultar todos los repartidores.
    fun observarRepartidores(): Flow<List<Repartidor>> {
        return dao.observarRepartidores().map { registros ->
            registros.map { it.aRepartidor() }
        }
    }

    // Consultar repartidores disponibles.
    fun observarDisponibles(): Flow<List<Repartidor>> {
        return dao.observarDisponibles().map { registros ->
            registros.map { it.aRepartidor() }
        }
    }

    // Consultar un repartidor por ID.
    suspend fun obtenerRepartidor(id: Int): Repartidor? {
        return dao.obtenerPorId(id)?.aRepartidor()
    }

    // Registrar un nuevo repartidor.
    suspend fun agregarRepartidor(
        nombre: String,
        telefono: String,
        disponible: Boolean = true
    ): Long {

        validarDatos(nombre, telefono)

        return dao.insertar(
            RepartidorEntity(
                nombre = nombre.trim(),
                telefono = telefono.trim(),
                disponible = disponible
            )
        )
    }

    // Actualizar datos y disponibilidad.
    suspend fun actualizarRepartidor(
        repartidor: Repartidor
    ): Boolean {

        validarDatos(
            repartidor.nombre,
            repartidor.telefono
        )

        val existente = dao.obtenerPorId(repartidor.id)
            ?: return false

        return dao.actualizar(
            existente.copy(
                nombre = repartidor.nombre.trim(),
                telefono = repartidor.telefono.trim(),
                disponible = repartidor.disponible
            )
        ) > 0
    }

    // Validar los campos obligatorios.
    private fun validarDatos(
        nombre: String,
        telefono: String
    ) {
        require(nombre.trim().length >= 2) {
            "El nombre debe tener al menos 2 caracteres"
        }

        require(telefono.isNotBlank()) {
            "El teléfono es obligatorio"
        }
    }

    // Convertir entidad Room a modelo de negocio.
    private fun RepartidorEntity.aRepartidor(): Repartidor {
        return Repartidor(
            id = id,
            nombre = nombre,
            telefono = telefono,
            disponible = disponible
        )
    }
}
