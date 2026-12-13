package com.example.pizzeriaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.model.ConsultaVeterinaria
import com.example.pizzeriaapp.model.ContenedorVeterinaria
import com.example.pizzeriaapp.model.Mascota
import com.example.pizzeriaapp.model.RepositorioConsultas
import com.example.pizzeriaapp.model.RepositorioMascotas

data class ConsultasUiState(
    val consultas: List<ConsultaVeterinaria> = emptyList(),
    val mascotas: List<Mascota> = emptyList(),
    val mensaje: String = ""
)

class ConsultasViewModel(
    private val repositorioConsultas: RepositorioConsultas =
        ContenedorVeterinaria.consultas,
    private val repositorioMascotas: RepositorioMascotas =
        ContenedorVeterinaria.mascotas
) : ViewModel() {

    private val _uiState = MutableLiveData(ConsultasUiState())

    val uiState: LiveData<ConsultasUiState> = _uiState

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        val estadoActual = _uiState.value ?: ConsultasUiState()

        _uiState.value = estadoActual.copy(
            consultas = repositorioConsultas.obtenerConsultas(),
            mascotas = repositorioMascotas.obtenerMascotas()
        )
    }

    fun registrarConsulta(
        mascotaId: Int,
        motivo: String
    ): Boolean {

        val registrada = repositorioConsultas.registrarConsulta(
            mascotaId = mascotaId,
            motivo = motivo
        )

        _uiState.value = ConsultasUiState(
            consultas = repositorioConsultas.obtenerConsultas(),
            mascotas = repositorioMascotas.obtenerMascotas(),
            mensaje = if (registrada) {
                "Consulta veterinaria registrada correctamente."
            } else {
                "No se pudo registrar la consulta. Revisa los datos."
            }
        )

        return registrada
    }

    fun actualizarEstadoConsulta(
        consultaId: Int,
        nuevoEstado: String
    ): Boolean {

        val consultaActual = repositorioConsultas
            .obtenerConsultas()
            .firstOrNull { it.id == consultaId }

        val actualizada = repositorioConsultas.actualizarEstadoConsulta(
            consultaId = consultaId,
            nuevoEstado = nuevoEstado
        )

        val mensajeResultado = when {
            actualizada ->
                "Consulta #$consultaId actualizada a $nuevoEstado."

            consultaActual == null ->
                "La consulta #$consultaId no existe."

            consultaActual.estado == "Finalizada" ->
                "La consulta ya está finalizada y no admite cambios."

            consultaActual.estado == "Cancelada" ->
                "La consulta está cancelada y no admite cambios."

            else ->
                "No se permite cambiar de ${consultaActual.estado} a $nuevoEstado."
        }

        val estadoActual = _uiState.value ?: ConsultasUiState()

        _uiState.value = estadoActual.copy(
            consultas = repositorioConsultas.obtenerConsultas(),
            mascotas = repositorioMascotas.obtenerMascotas(),
            mensaje = mensajeResultado
        )

        return actualizada
    }

    fun limpiarMensaje() {
        val estadoActual = _uiState.value ?: ConsultasUiState()

        _uiState.value = estadoActual.copy(
            mensaje = ""
        )
    }
}