package com.example.pizzeriaapp.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.pizzeriaapp.model.VeterinariaRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ViewModelsVeterinariaTest {

    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private lateinit var repositorio: VeterinariaRepository

    @Before
    fun preparar() {
        repositorio = VeterinariaRepository()
    }

    private fun crearDueno(): Int {
        val registrado = repositorio.registrarDueno(
            "Matias Gonzalez",
            "+56912345678",
            "matias@example.com",
            "Concepcion 456"
        )

        assertTrue(registrado)
        return repositorio.obtenerDuenos().single().id
    }

    private fun crearMascota(): Int {
        val duenoId = crearDueno()

        val registrada = repositorio.registrarMascota(
            "Motita",
            "Gato",
            3,
            duenoId
        )

        assertTrue(registrada)
        return repositorio.obtenerMascotas().single().id
    }

    @Test
    fun duenos_registroValidoActualizaEstado() {
        val vm = DuenosViewModel(repositorio)

        val resultado = vm.registrarDueno(
            "Matias Gonzalez",
            "+56912345678",
            "matias@example.com",
            "Concepcion 456"
        )

        assertTrue(resultado)
        assertEquals(1, vm.uiState.value!!.duenos.size)
        assertEquals(
            "Dueño registrado correctamente.",
            vm.uiState.value!!.mensaje
        )
    }

    @Test
    fun duenos_rechazaCorreoDuplicado() {
        val vm = DuenosViewModel(repositorio)

        assertTrue(
            vm.registrarDueno(
                "Matias Gonzalez",
                "+56912345678",
                "matias@example.com",
                "Concepcion 456"
            )
        )

        val duplicado = vm.registrarDueno(
            "Otro Dueno",
            "+56987654321",
            "MATIAS@example.com",
            "Talcahuano 123"
        )

        assertFalse(duplicado)
        assertEquals(1, vm.uiState.value!!.duenos.size)
    }

    @Test
    fun duenos_limpiaSuMensaje() {
        val vm = DuenosViewModel(repositorio)

        vm.registrarDueno(
            "Matias Gonzalez",
            "+56912345678",
            "matias@example.com",
            "Concepcion 456"
        )

        vm.limpiarMensaje()

        assertEquals("", vm.uiState.value!!.mensaje)
        assertEquals(1, vm.uiState.value!!.duenos.size)
    }

    @Test
    fun mascotas_registroValidoActualizaEstado() {
        val duenoId = crearDueno()

        val vm = MascotasViewModel(
            repositorio,
            repositorio
        )

        val resultado = vm.registrarMascota(
            "Motita",
            "Gato",
            3,
            duenoId
        )

        assertTrue(resultado)
        assertEquals(1, vm.uiState.value!!.mascotas.size)
        assertEquals(1, vm.uiState.value!!.duenos.size)
        assertEquals(
            duenoId,
            vm.uiState.value!!.mascotas.single().duenoId
        )
    }

    @Test
    fun mascotas_rechazaDuenoInexistente() {
        val vm = MascotasViewModel(
            repositorio,
            repositorio
        )

        val resultado = vm.registrarMascota(
            "Motita",
            "Gato",
            3,
            999
        )

        assertFalse(resultado)
        assertTrue(vm.uiState.value!!.mascotas.isEmpty())
    }

    @Test
    fun mascotas_rechazaRegistroDuplicado() {
        val duenoId = crearDueno()

        val vm = MascotasViewModel(
            repositorio,
            repositorio
        )

        assertTrue(
            vm.registrarMascota("Motita", "Gato", 3, duenoId)
        )

        assertFalse(
            vm.registrarMascota("Motita", "Gato", 3, duenoId)
        )

        assertEquals(1, vm.uiState.value!!.mascotas.size)
    }

    @Test
    fun consultas_registroValidoActualizaEstado() {
        val mascotaId = crearMascota()

        val vm = ConsultasViewModel(
            repositorio,
            repositorio
        )

        val resultado = vm.registrarConsulta(
            mascotaId,
            "Control veterinario general"
        )

        assertTrue(resultado)
        assertEquals(1, vm.uiState.value!!.consultas.size)
        assertEquals(1, vm.uiState.value!!.mascotas.size)
        assertEquals(
            mascotaId,
            vm.uiState.value!!.consultas.single().mascotaId
        )
    }

    @Test
    fun consultas_rechazaMascotaInexistente() {
        val vm = ConsultasViewModel(
            repositorio,
            repositorio
        )

        val resultado = vm.registrarConsulta(
            999,
            "Control veterinario general"
        )

        assertFalse(resultado)
        assertTrue(vm.uiState.value!!.consultas.isEmpty())
    }

    @Test
    fun consultas_rechazaMotivoInvalido() {
        val mascotaId = crearMascota()

        val vm = ConsultasViewModel(
            repositorio,
            repositorio
        )

        val resultado = vm.registrarConsulta(
            mascotaId,
            "ABC"
        )

        assertFalse(resultado)
        assertTrue(vm.uiState.value!!.consultas.isEmpty())
    }

    @Test
    fun inicio_actualizaContadoresDesdeRepositorios() {
        val vm = InicioViewModel(
            repositorio,
            repositorio,
            repositorio
        )

        assertEquals(0, vm.uiState.value!!.totalDuenos)
        assertEquals(0, vm.uiState.value!!.totalMascotas)
        assertEquals(0, vm.uiState.value!!.totalConsultas)

        val mascotaId = crearMascota()

        assertTrue(
            repositorio.registrarConsulta(
                mascotaId,
                "Control veterinario general"
            )
        )


        // Una consulta pendiente no cuenta como realizada.
        vm.actualizarResumen()
        assertEquals(0, vm.uiState.value!!.totalConsultas)

        // Obtener la consulta recién registrada.
        val consultaId = repositorio.obtenerConsultas().first().id

        // Simular el proceso completo de atención.
        assertTrue(
            repositorio.actualizarEstadoConsulta(
                consultaId,
                "En atención"
            )
        )

        assertTrue(
            repositorio.actualizarEstadoConsulta(
                consultaId,
                "Finalizada"
            )
        )

        // Actualizar el resumen después de finalizar.
        vm.actualizarResumen()

        val estado = vm.uiState.value!!

        assertEquals(1, estado.totalDuenos)
        assertEquals(1, estado.totalMascotas)
        assertEquals(1, estado.totalConsultas)
        assertEquals("Matias Gonzalez", estado.ultimoDueno)

    }
}