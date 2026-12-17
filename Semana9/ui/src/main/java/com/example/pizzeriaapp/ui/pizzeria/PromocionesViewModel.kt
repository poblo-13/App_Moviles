
package com.example.pizzeriaapp.ui.pizzeria

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.pizzeria.RepositorioPromocionesRoom
import com.example.pizzeriaapp.model.pizzeria.database.PromocionEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class PromocionesViewModel(
    private val repositorio: RepositorioPromocionesRoom
) : ViewModel() {

    var promociones by mutableStateOf<List<PromocionEntity>>(emptyList())
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var procesando by mutableStateOf(false)
        private set

    init {
        cargarPromociones()
    }

    // Observar automáticamente las promociones guardadas en Room.
    private fun cargarPromociones() {
        viewModelScope.launch {
            repositorio.observarTodas()
                .catch {
                    mensajeError = "No se pudieron cargar las promociones."
                }
                .collect { registros ->
                    promociones = registros
                    mensajeError = null
                }
        }
    }

    // Registrar una promoción y devolver su ID si se guardó.
    suspend fun crearPromocion(
        titulo: String,
        descripcion: String,
        descuentoPorcentaje: Int
    ): Long? {

        if (procesando) return null

        procesando = true
        mensajeError = null

        return try {
            repositorio.crearPromocion(
                titulo = titulo,
                descripcion = descripcion,
                descuentoPorcentaje = descuentoPorcentaje
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            mensajeError = e.message ?: "Datos de promoción inválidos."
            null
        } catch (e: Exception) {
            mensajeError = "No se pudo guardar la promoción."
            null
        } finally {
            procesando = false
        }
    }

    // Activar o desactivar una promoción.
    suspend fun cambiarEstado(
        promocionId: Int,
        activa: Boolean
    ): Boolean {

        if (procesando) return false

        procesando = true
        mensajeError = null

        return try {
            repositorio.cambiarEstado(
                promocionId = promocionId,
                activa = activa
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            mensajeError = "No se pudo actualizar la promoción."
            false
        } finally {
            procesando = false
        }
    }

    fun limpiarError() {
        mensajeError = null
    }
}
