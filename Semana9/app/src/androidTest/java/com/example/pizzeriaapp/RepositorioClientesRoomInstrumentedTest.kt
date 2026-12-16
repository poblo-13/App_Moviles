
package com.example.pizzeriaapp

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pizzeriaapp.model.pizzeria.RepositorioClientesRoom
import com.example.pizzeriaapp.model.pizzeria.database.PizzeriaDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepositorioClientesRoomInstrumentedTest {

    private lateinit var baseDatos: PizzeriaDatabase
    private lateinit var repositorio: RepositorioClientesRoom

    @Before
    fun preparar() {

        val contexto = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        baseDatos = Room.inMemoryDatabaseBuilder(
            contexto,
            PizzeriaDatabase::class.java
        ).build()

        repositorio = RepositorioClientesRoom(
            baseDatos.clienteDao()
        )
    }

    @After
    fun cerrar() {
        baseDatos.close()
    }

    // CREAR
    @Test
    fun registrarCliente_guardaEnRoom() = runBlocking {

        val id = repositorio.agregarCliente(
            nombre = "Ana",
            telefono = "912345678",
            direccion = "Concepción"
        )

        val cliente = repositorio.obtenerCliente(id.toInt())

        assertNotNull(cliente)
        assertEquals("Ana", cliente?.nombre)
        assertEquals("Concepción", cliente?.direccion)
    }

    // ACTUALIZAR
    @Test
    fun actualizarCliente_modificaRegistro() = runBlocking {

        val id = repositorio.agregarCliente(
            nombre = "Pedro",
            telefono = "912345678",
            direccion = "Concepción"
        )

        val cliente = repositorio.obtenerCliente(id.toInt())

        assertNotNull(cliente)

        val actualizado = repositorio.actualizarCliente(
            cliente!!.copy(
                telefono = "987654321",
                direccion = "San Pedro"
            )
        )

        assertTrue(actualizado)

        val resultado = repositorio.obtenerCliente(id.toInt())

        assertEquals("987654321", resultado?.telefono)
        assertEquals("San Pedro", resultado?.direccion)
    }

    // ELIMINAR
    @Test
    fun eliminarCliente_borraRegistro() = runBlocking {

        val id = repositorio.agregarCliente(
            nombre = "Camila",
            telefono = "912345678",
            direccion = "Talcahuano"
        )

        val eliminado = repositorio.eliminarCliente(id.toInt())

        assertTrue(eliminado)
        assertNull(repositorio.obtenerCliente(id.toInt()))
    }

    // LISTAR Y ORDENAR
    @Test
    fun observarClientes_devuelveListaOrdenada() = runBlocking {

        repositorio.agregarCliente(
            "Pedro",
            "912345678",
            "Concepción"
        )

        repositorio.agregarCliente(
            "Ana",
            "987654321",
            "San Pedro"
        )

        val clientes = repositorio.observarClientes().first()

        assertEquals(2, clientes.size)
        assertEquals("Ana", clientes[0].nombre)
        assertEquals("Pedro", clientes[1].nombre)
    }

    // BUSCAR
    @Test
    fun buscarClientes_filtraPorNombre() = runBlocking {

        repositorio.agregarCliente(
            "Camila",
            "912345678",
            "Concepción"
        )

        repositorio.agregarCliente(
            "Felipe",
            "987654321",
            "Penco"
        )

        val resultados = repositorio.buscarClientes("cami").first()

        assertEquals(1, resultados.size)
        assertEquals("Camila", resultados.first().nombre)
    }

    // VALIDAR NOMBRE
    @Test
    fun registrarCliente_rechazaNombreCorto() = runBlocking {

        val resultado = runCatching {
            repositorio.agregarCliente(
                nombre = "A",
                telefono = "912345678",
                direccion = "Concepción"
            )
        }

        assertTrue(
            resultado.exceptionOrNull() is IllegalArgumentException
        )

        assertTrue(
            repositorio.observarClientes().first().isEmpty()
        )
    }

    // VALIDAR TELÉFONO
    @Test
    fun registrarCliente_rechazaTelefonoInvalido() = runBlocking {

        val resultado = runCatching {
            repositorio.agregarCliente(
                nombre = "Ana",
                telefono = "123",
                direccion = "Concepción"
            )
        }

        assertTrue(
            resultado.exceptionOrNull() is IllegalArgumentException
        )

        assertTrue(
            repositorio.observarClientes().first().isEmpty()
        )
    }

    // VALIDAR DIRECCIÓN
    @Test
    fun registrarCliente_rechazaDireccionCorta() = runBlocking {

        val resultado = runCatching {
            repositorio.agregarCliente(
                nombre = "Ana",
                telefono = "912345678",
                direccion = "Av 2"
            )
        }

        assertTrue(
            resultado.exceptionOrNull() is IllegalArgumentException
        )

        assertTrue(
            repositorio.observarClientes().first().isEmpty()
        )
    }

    // IMPEDIR ACTUALIZACIONES INVÁLIDAS
    @Test
    fun actualizarCliente_rechazaTelefonoInvalido() = runBlocking {

        val id = repositorio.agregarCliente(
            nombre = "Ana",
            telefono = "912345678",
            direccion = "Concepción"
        )

        val cliente = repositorio.obtenerCliente(id.toInt())

        assertNotNull(cliente)

        val resultado = runCatching {
            repositorio.actualizarCliente(
                cliente!!.copy(
                    telefono = "123"
                )
            )
        }

        assertTrue(
            resultado.exceptionOrNull() is IllegalArgumentException
        )

        val clienteGuardado =
            repositorio.obtenerCliente(id.toInt())

        assertEquals(
            "912345678",
            clienteGuardado?.telefono
        )
    }
}
