
package com.example.pizzeriaapp

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pizzeriaapp.model.pizzeria.RepositorioClientesRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioPedidosRoom
import com.example.pizzeriaapp.model.pizzeria.database.PizzeriaDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IntegridadPedidosRoomInstrumentedTest {

    private lateinit var baseDatos: PizzeriaDatabase
    private lateinit var repositorioClientes: RepositorioClientesRoom
    private lateinit var repositorioPedidos: RepositorioPedidosRoom

    @Before
    fun preparar() {

        val contexto = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        // Base de datos aislada para cada prueba.
        baseDatos = Room.inMemoryDatabaseBuilder(
            contexto,
            PizzeriaDatabase::class.java
        ).build()

        repositorioClientes = RepositorioClientesRoom(
            baseDatos.clienteDao()
        )

        repositorioPedidos = RepositorioPedidosRoom(
            baseDatos
        )
    }

    @After
    fun cerrar() {
        baseDatos.close()
    }

    @Test
    fun eliminarClienteConPedidos_noEliminaSusDatos() = runBlocking {

        // 1. Registrar un cliente.
        val clienteId = repositorioClientes.agregarCliente(
            nombre = "Juan",
            telefono = "912345678",
            direccion = "Concepción"
        ).toInt()

        // 2. Registrar un pedido asociado.
        val pedidoId = repositorioPedidos.crearPedido(
            clienteId = clienteId,
            tipoPizza = "Pepperoni",
            ingredientes = "Queso y pepperoni",
            tamano = "Familiar",
            cantidad = 1,
            preferenciasEntrega = "Entregar en portería"
        ).toInt()

        // 3. Intentar eliminar el cliente.
        val resultado = runCatching {
            repositorioClientes.eliminarCliente(clienteId)
        }

        // 4. Room debe impedir la eliminación.
        assertTrue(
            "No debe poder eliminarse un cliente con pedidos",
            resultado.isFailure
        )

        // 5. El cliente debe seguir existiendo.
        val clienteGuardado =
            repositorioClientes.obtenerCliente(clienteId)

        assertNotNull(clienteGuardado)
        assertEquals("Juan", clienteGuardado?.nombre)

        // 6. El pedido tampoco debe perderse.
        val pedidoGuardado =
            repositorioPedidos.obtenerPedido(pedidoId)

        assertNotNull(pedidoGuardado)
        assertEquals(clienteId, pedidoGuardado?.clienteId)
        assertEquals("Pepperoni", pedidoGuardado?.tipoPizza)
    }
}
