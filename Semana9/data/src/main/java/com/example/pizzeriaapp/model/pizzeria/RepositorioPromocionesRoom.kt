
package com.example.pizzeriaapp.model.pizzeria

import com.example.pizzeriaapp.model.pizzeria.database.PromocionDao
import com.example.pizzeriaapp.model.pizzeria.database.PromocionEntity
import kotlinx.coroutines.flow.Flow

class RepositorioPromocionesRoom(
    private val promocionDao: PromocionDao
) {

    // Todas las promociones para el administrador.
    fun observarTodas(): Flow<List<PromocionEntity>> {
        return promocionDao.observarTodas()
    }

    // Promociones activas para el portal del cliente.
    fun observarActivas(): Flow<List<PromocionEntity>> {
        return promocionDao.observarActivas()
    }

    // Registrar una nueva promoción.
    suspend fun crearPromocion(
        titulo: String,
        descripcion: String,
        descuentoPorcentaje: Int
    ): Long {

        val tituloLimpio = titulo.trim()
        val descripcionLimpia = descripcion.trim()

        require(tituloLimpio.isNotBlank()) {
            "Debes ingresar un título"
        }

        require(descripcionLimpia.isNotBlank()) {
            "Debes ingresar una descripción"
        }

        require(descuentoPorcentaje in 1..100) {
            "El descuento debe estar entre 1 y 100 %"
        }

        return promocionDao.insertar(
            PromocionEntity(
                titulo = tituloLimpio,
                descripcion = descripcionLimpia,
                descuentoPorcentaje = descuentoPorcentaje,
                activa = true
            )
        )
    }

    // Activar o desactivar una promoción.
    suspend fun cambiarEstado(
        promocionId: Int,
        activa: Boolean
    ): Boolean {

        require(promocionId > 0) {
            "La promoción no es válida"
        }

        return promocionDao.cambiarEstado(
            promocionId = promocionId,
            activa = activa
        ) > 0
    }
}
