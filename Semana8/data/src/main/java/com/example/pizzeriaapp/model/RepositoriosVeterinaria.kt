package com.example.pizzeriaapp.model

// Contrato para gestionar dueños.
interface RepositorioDuenos {
    fun registrarDueno(
        nombre: String,
        telefono: String,
        correo: String,
        direccion: String
    ): Boolean

    fun obtenerDuenos(): List<Dueno>

    fun obtenerUltimoDueno(): String
}

// Contrato para gestionar mascotas.
interface RepositorioMascotas {
    fun registrarMascota(
        nombre: String,
        especie: String,
        edad: Int,
        duenoId: Int
    ): Boolean

    fun obtenerMascotas(): List<Mascota>
}

// Contrato para gestionar consultas veterinarias.
interface RepositorioConsultas {
    fun registrarConsulta(
        mascotaId: Int,
        motivo: String
    ): Boolean

    fun obtenerConsultas(): List<ConsultaVeterinaria>

    fun actualizarEstadoConsulta(
        consultaId: Int,
        nuevoEstado: String
    ): Boolean
}