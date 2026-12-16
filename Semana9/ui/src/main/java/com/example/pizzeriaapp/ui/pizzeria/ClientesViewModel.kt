
package com.example.pizzeriaapp.ui.pizzeria

import android.database.sqlite.SQLiteConstraintException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.pizzeria.Cliente
import com.example.pizzeriaapp.model.pizzeria.RepositorioClientesRoom
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class ClientesViewModel(
    private val repositorio: RepositorioClientesRoom
) : ViewModel() {

    private val _clientes = mutableStateListOf<Cliente>()

    var busqueda by mutableStateOf("")
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var procesando by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            repositorio.observarClientes()
                .catch {
                    mensajeError =
                        "No se pudieron cargar los clientes"
                }
                .collect { clientes ->
                    _clientes.clear()
                    _clientes.addAll(clientes)
                }
        }
    }

    // Buscar clientes por nombre o teléfono.
    val clientesFiltrados: List<Cliente>
        get() = _clientes.filter { cliente ->
            cliente.nombre.contains(
                busqueda,
                ignoreCase = true
            ) ||
                    cliente.telefono.contains(
                        busqueda,
                        ignoreCase = true
                    )
        }

    fun actualizarBusqueda(texto: String) {
        busqueda = texto
    }

    // Crear o actualizar clientes.
    suspend fun guardarCliente(
        id: Int?,
        nombre: String,
        telefono: String,
        direccion: String,
        preferenciasCompra: String
    ): Boolean {

        if (procesando) return false

        mensajeError = null
        procesando = true

        return try {

            if (id == null) {

                repositorio.agregarCliente(
                    nombre = nombre,
                    telefono = telefono,
                    direccion = direccion,
                    preferenciasCompra = preferenciasCompra
                )

                true

            } else {

                val actual = repositorio.obtenerCliente(id)

                if (actual == null) {

                    mensajeError = "No se encontró el cliente"
                    false

                } else {

                    val actualizado =
                        repositorio.actualizarCliente(
                            actual.copy(
                                nombre = nombre,
                                telefono = telefono,
                                direccion = direccion,
                                preferenciasCompra =
                                    preferenciasCompra
                            )
                        )

                    if (!actualizado) {
                        mensajeError =
                            "No se pudo actualizar el cliente"
                    }

                    actualizado
                }
            }

        } catch (error: CancellationException) {
            throw error

        } catch (error: IllegalArgumentException) {
            mensajeError =
                error.message ?: "Datos inválidos"
            false

        } catch (error: Exception) {
            mensajeError =
                "Ocurrió un error al guardar el cliente"
            false

        } finally {
            procesando = false
        }
    }

    // Eliminar clientes respetando las relaciones de Room.
    suspend fun eliminarCliente(id: Int): Boolean {

        if (procesando) return false

        mensajeError = null
        procesando = true

        return try {

            val eliminado = repositorio.eliminarCliente(id)

            if (!eliminado) {
                mensajeError =
                    "No se pudo eliminar el cliente"
            }

            eliminado

        } catch (error: CancellationException) {
            throw error

        } catch (error: Exception) {

            // Detectar restricciones de clave foránea.
            // También revisamos causas internas, porque Room
            // puede propagar una excepción anidada.
            val restriccion = generateSequence<Throwable>(
                error
            ) { it.cause }.any { causa ->

                causa is SQLiteConstraintException ||
                        causa.message.orEmpty().contains(
                            "FOREIGN KEY",
                            ignoreCase = true
                        )
            }

            mensajeError = if (restriccion) {
                "No puedes eliminar este cliente porque " +
                        "tiene pedidos registrados."
            } else {
                "Ocurrió un error al eliminar el cliente"
            }

            false

        } finally {
            procesando = false
        }
    }

    fun limpiarError() {
        mensajeError = null
    }
}
