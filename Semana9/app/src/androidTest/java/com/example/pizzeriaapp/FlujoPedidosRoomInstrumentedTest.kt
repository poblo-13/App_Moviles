
package com.example.pizzeriaapp

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pizzeriaapp.model.pizzeria.EstadoPedido
import com.example.pizzeriaapp.model.pizzeria.RepositorioClientesRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioPedidosRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioRepartidoresRoom
import com.example.pizzeriaapp.model.pizzeria.database.PizzeriaDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FlujoPedidosRoomInstrumentedTest {

    private lateinit var database: PizzeriaDatabase
    private lateinit var clientes: RepositorioClientesRoom
    private lateinit var pedidos: RepositorioPedidosRoom
    private lateinit var repartidores: RepositorioRepartidoresRoom

    @Before
    fun preparar() {
        val contexto = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            contexto,
            PizzeriaDatabase::class.java
        ).build()

        clientes = RepositorioClientesRoom(
            database.clienteDao()
        )

        pedidos = RepositorioPedidosRoom(database)

        repartidores = RepositorioRepartidoresRoom(
            database.repartidorDao()
        )
    }

    @After
    fun cerrar() {
        database.close()
    }

    @Test
    fun pedidoCompleto_registraTodosLosEstados() = runBlocking {

        // Registrar cliente.
        val clienteId = clientes.agregarCliente(
            nombre = "Juan",
            telefono = "912345678",
            direccion = "Concepción"
        ).toInt()

        // Crear pedido.
        val pedidoId = pedidos.crearPedido(
            clienteId = clienteId,
            tipoPizza = "Pepperoni",
            ingredientes = "Queso y pepperoni",
            tamano = "Familiar",
            cantidad = 2,
            preferenciasEntrega = "Portería"
        ).toInt()

        assertEquals(
            EstadoPedido.EN_PREPARACION,
            pedidos.obtenerPedido(pedidoId)?.estado
        )

        // Registrar repartidor.
        val repartidorId = repartidores.agregarRepartidor(
            nombre = "Carlos",
            telefono = "987654321"
        ).toInt()

        // Asignarlo al pedido.
        assertTrue(
            pedidos.asignarRepartidor(
                pedidoId,
                repartidorId
            )
        )

        // Cambiar a En camino.
        assertTrue(
            pedidos.cambiarEstado(
                pedidoId,
                EstadoPedido.EN_CAMINO
            )
        )

        // Cambiar a Entregado.
        assertTrue(
            pedidos.cambiarEstado(
                pedidoId,
                EstadoPedido.ENTREGADO
            )
        )

        // Comprobar estado final.
        val resultado = pedidos.obtenerPedido(pedidoId)

        assertNotNull(resultado)
        assertEquals(
            EstadoPedido.ENTREGADO,
            resultado?.estado
        )
        assertEquals(
            repartidorId,
            resultado?.repartidorId
        )

        // Comprobar historial.
        val historial = pedidos.observarHistorial(
            pedidoId
        ).first()

        assertEquals(3, historial.size)

        assertEquals(
            listOf(
                EstadoPedido.ENTREGADO,
                EstadoPedido.EN_CAMINO,
                EstadoPedido.EN_PREPARACION
            ),
            historial.map { it.estadoNuevo }
        )
    }

    @Test
    fun pedidoSinRepartidor_noPuedeSalirACamino() = runBlocking {

        val clienteId = clientes.agregarCliente(
            "Ana",
            "912345678",
            "San Pedro"
        ).toInt()

        val pedidoId = pedidos.crearPedido(
            clienteId = clienteId,
            tipoPizza = "Margarita",
            ingredientes = "Queso y tomate",
            tamano = "Mediana",
            cantidad = 1
        ).toInt()

        val resultado = runCatching {
            pedidos.cambiarEstado(
                pedidoId,
                EstadoPedido.EN_CAMINO
            )
        }

        assertTrue(
            resultado.exceptionOrNull() is IllegalArgumentException
        )

        assertEquals(
            EstadoPedido.EN_PREPARACION,
            pedidos.obtenerPedido(pedidoId)?.estado
        )
    }

    // REPARTIDOR SIN PEDIDOS: SE PUEDE ELIMINAR
    @Test
    fun repartidorSinPedidos_puedeEliminarse() = runBlocking {

        // Registrar un repartidor.
        val repartidorId = repartidores.agregarRepartidor(
            nombre = "Carlos",
            telefono = "987654321"
        ).toInt()

        // Comprobar que existe.
        assertNotNull(
            repartidores.obtenerRepartidor(repartidorId)
        )

        // Eliminar al repartidor.
        val eliminado = repartidores.eliminarRepartidor(
            repartidorId
        )

        // Debe eliminarse correctamente.
        assertTrue(eliminado)

        assertNull(
            repartidores.obtenerRepartidor(repartidorId)
        )
    }

    // REPARTIDOR CON PEDIDOS: NO SE PUEDE ELIMINAR
    @Test
    fun repartidorConPedidos_noPuedeEliminarse() = runBlocking {

        // Registrar un cliente.
        val clienteId = clientes.agregarCliente(
            nombre = "Ana",
            telefono = "912345678",
            direccion = "Concepción"
        ).toInt()

        // Registrar un pedido.
        val pedidoId = pedidos.crearPedido(
            clienteId = clienteId,
            tipoPizza = "Margarita",
            ingredientes = "Queso y tomate",
            tamano = "Mediana",
            cantidad = 1
        ).toInt()

        // Registrar un repartidor.
        val repartidorId = repartidores.agregarRepartidor(
            nombre = "Pedro",
            telefono = "987654321"
        ).toInt()

        // Asignarlo al pedido.
        assertTrue(
            pedidos.asignarRepartidor(
                pedidoId,
                repartidorId
            )
        )

        // Intentar eliminarlo.
        val resultado = runCatching {
            repartidores.eliminarRepartidor(
                repartidorId
            )
        }

        // La operación debe ser rechazada.
        assertTrue(
            resultado.exceptionOrNull()
                    is IllegalArgumentException
        )

        // El repartidor debe seguir existiendo.
        assertNotNull(
            repartidores.obtenerRepartidor(repartidorId)
        )

        // El pedido debe conservar su asignación.
        assertEquals(
            repartidorId,
            pedidos.obtenerPedido(pedidoId)?.repartidorId
        )
    }
}
