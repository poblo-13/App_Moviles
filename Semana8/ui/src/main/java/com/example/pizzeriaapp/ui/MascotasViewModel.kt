package com.example.pizzeriaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.model.ContenedorVeterinaria
import com.example.pizzeriaapp.model.Dueno
import com.example.pizzeriaapp.model.Mascota
import com.example.pizzeriaapp.model.RepositorioDuenos
import com.example.pizzeriaapp.model.RepositorioMascotas

data class MascotasUiState(
    val mascotas: List<Mascota> = emptyList(),
    val duenos: List<Dueno> = emptyList(),
    val mensaje: String = ""
)

class MascotasViewModel(
    private val repositorioMascotas: RepositorioMascotas =
        ContenedorVeterinaria.mascotas,
    private val repositorioDuenos: RepositorioDuenos =
        ContenedorVeterinaria.duenos
) : ViewModel() {

    private val _uiState = MutableLiveData(MascotasUiState())

    val uiState: LiveData<MascotasUiState> = _uiState

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        val estadoActual = _uiState.value ?: MascotasUiState()

        _uiState.value = estadoActual.copy(
            mascotas = repositorioMascotas.obtenerMascotas(),
            duenos = repositorioDuenos.obtenerDuenos()
        )
    }

    fun registrarMascota(
        nombre: String,
        especie: String,
        edad: Int,
        duenoId: Int
    ): Boolean {

        val registrada = repositorioMascotas.registrarMascota(
            nombre = nombre,
            especie = especie,
            edad = edad,
            duenoId = duenoId
        )

        _uiState.value = MascotasUiState(
            mascotas = repositorioMascotas.obtenerMascotas(),
            duenos = repositorioDuenos.obtenerDuenos(),
            mensaje = if (registrada) {
                "Mascota registrada correctamente."
            } else {
                "No se pudo registrar la mascota. Revisa los datos o si ya existe."
            }
        )

        return registrada
    }

    fun limpiarMensaje() {
        val estadoActual = _uiState.value ?: MascotasUiState()

        _uiState.value = estadoActual.copy(
            mensaje = ""
        )
    }
}