package com.example.pizzeriaapp.model

// Centraliza el acceso a una única instancia del repositorio.
object ContenedorVeterinaria {

    private val almacenamiento: VeterinariaRepository by lazy {
        VeterinariaRepository()
    }

    val duenos: RepositorioDuenos
        get() = almacenamiento

    val mascotas: RepositorioMascotas
        get() = almacenamiento

    val consultas: RepositorioConsultas
        get() = almacenamiento

    // Acceso temporal para el ViewModel existente.
    val repositorioCompartido: VeterinariaRepository
        get() = almacenamiento
}
