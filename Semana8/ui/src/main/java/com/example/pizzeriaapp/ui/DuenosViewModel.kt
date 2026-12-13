package com.example.pizzeriaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.model.ContenedorVeterinaria
import com.example.pizzeriaapp.model.Dueno
import com.example.pizzeriaapp.model.RepositorioDuenos

// Estado exclusivo de la pantalla Dueños.
data class DuenosUiState(
    val duenos: List<Dueno> = emptyList(),
    val mensaje: String = ""
)

class DuenosViewModel(
    private val repositorio: RepositorioDuenos =
        ContenedorVeterinaria.duenos
) : ViewModel() {

    private val _uiState = MutableLiveData(DuenosUiState())
    val uiState: LiveData<DuenosUiState> = _uiState

    init {
        cargarDuenos()
    }

    fun cargarDuenos() {
        val estadoActual = _uiState.value ?: DuenosUiState()

        _uiState.value = estadoActual.copy(
            duenos = repositorio.obtenerDuenos()
        )
    }

    fun registrarDueno(
        nombre: String,
        telefono: String,
        correo: String,
        direccion: String
    ): Boolean {
        val registrado = repositorio.registrarDueno(
            nombre,
            telefono,
            correo,
            direccion
        )

        _uiState.value = DuenosUiState(
            duenos = repositorio.obtenerDuenos(),
            mensaje = if (registrado) {
                "Dueño registrado correctamente."
            } else {
                "No se pudo registrar al dueño. Revisa los datos o el correo duplicado."
            }
        )

        return registrado
    }

    fun limpiarMensaje() {
        val estadoActual = _uiState.value ?: DuenosUiState()

        _uiState.value = estadoActual.copy(
            mensaje = ""
        )
    }
}
