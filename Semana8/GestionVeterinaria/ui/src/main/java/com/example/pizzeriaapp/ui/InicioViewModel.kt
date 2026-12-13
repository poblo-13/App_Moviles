package com.example.pizzeriaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.model.ContenedorVeterinaria
import com.example.pizzeriaapp.model.RepositorioConsultas
import com.example.pizzeriaapp.model.RepositorioDuenos
import com.example.pizzeriaapp.model.RepositorioMascotas

data class InicioUiState(
    val totalDuenos: Int = 0,
    val totalMascotas: Int = 0,
    val totalConsultas: Int = 0,
    val ultimoDueno: String = "Sin registros"
)

class InicioViewModel(
    private val repositorioDuenos: RepositorioDuenos =
        ContenedorVeterinaria.duenos,
    private val repositorioMascotas: RepositorioMascotas =
        ContenedorVeterinaria.mascotas,
    private val repositorioConsultas: RepositorioConsultas =
        ContenedorVeterinaria.consultas
) : ViewModel() {

    private val _uiState = MutableLiveData(InicioUiState())

    val uiState: LiveData<InicioUiState> = _uiState

    init {
        actualizarResumen()
    }

    fun actualizarResumen() {
        val duenos = repositorioDuenos.obtenerDuenos()
        val mascotas = repositorioMascotas.obtenerMascotas()
        val consultas = repositorioConsultas.obtenerConsultas()

        val consultasRealizadas = consultas.count {
            it.estado == "Finalizada"
        }

        _uiState.value = InicioUiState(
            totalDuenos = duenos.size,
            totalMascotas = mascotas.size,
            totalConsultas = consultasRealizadas,
            ultimoDueno = repositorioDuenos.obtenerUltimoDueno()
        )
    }
}
