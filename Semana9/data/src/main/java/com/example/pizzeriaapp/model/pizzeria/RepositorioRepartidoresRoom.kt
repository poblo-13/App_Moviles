
package com.example.pizzeriaapp.model.pizzeria

import com.example.pizzeriaapp.model.pizzeria.database.RepartidorDao
import com.example.pizzeriaapp.model.pizzeria.database.RepartidorEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.pizzeriaapp.utils.Validaciones

class RepositorioRepartidoresRoom(
    private val dao: RepartidorDao
) {

    // Observar todos los repartidores.
    fun observarRepartidores(): Flow<List<Repartidor>> {
        return dao.observarRepartidores().map { registros ->
            registros.map { it.aRepartidor() }
        }
    }

    // Observar repartidores disponibles.
    fun observarDisponibles(): Flow<List<Repartidor>> {
        return dao.observarDisponibles().map { registros ->
            registros.map { it.aRepartidor() }
        }
    }

    // Obtener un repartidor por ID.
    suspend fun obtenerRepartidor(id: Int): Repartidor? {
        return dao.obtenerPorId(id)?.aRepartidor()
    }

    // Registrar un repartidor.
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

    // Actualizar información y disponibilidad.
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

    // Eliminar únicamente repartidores sin pedidos.
    suspend fun eliminarRepartidor(id: Int): Boolean {

        val repartidor = dao.obtenerPorId(id)
            ?: return false

        val pedidosAsociados = dao.contarPedidosAsignados(id)

        require(pedidosAsociados == 0) {
            "No puedes eliminar este repartidor porque " +
                    "tiene pedidos registrados."
        }

        return dao.eliminar(repartidor) > 0
    }

    // Validaciones de datos.
    private fun validarDatos(
        nombre: String,
        telefono: String
    ) {

        require(Validaciones.nombreValido(nombre)) {
            "El nombre debe tener al menos 2 caracteres"
        }

        require(Validaciones.telefonoValido(telefono)) {
            "Ingresa un teléfono chileno válido de 9 dígitos o con +56"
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
