
package com.example.pizzeriaapp.model.pizzeria

import org.junit.Assert.*
import org.junit.Test

class RepositorioClientesTest {

    @Test
    fun agregarCliente_guardaCorrectamente() {
        val repositorio = RepositorioClientes()

        val cliente = repositorio.agregarCliente(
            nombre = "Pablo",
            telefono = "912345678",
            direccion = "Concepción"
        )

        assertEquals(1, cliente.id)
        assertEquals("Pablo", cliente.nombre)
        assertEquals(1, repositorio.obtenerClientes().size)
    }

    @Test
    fun obtenerClientes_ordenaPorNombre() {
        val repositorio = RepositorioClientes()

        repositorio.agregarCliente("Pedro", "111111111", "Concepción")
        repositorio.agregarCliente("Ana", "222222222", "San Pedro")

        val clientes = repositorio.obtenerClientes()

        assertEquals("Ana", clientes[0].nombre)
        assertEquals("Pedro", clientes[1].nombre)
    }

    @Test
    fun actualizarCliente_modificaLosDatos() {
        val repositorio = RepositorioClientes()

        val cliente = repositorio.agregarCliente(
            "Pablo", "912345678", "Concepción"
        )

        val resultado = repositorio.actualizarCliente(
            cliente.copy(
                telefono = "987654321",
                direccion = "Talcahuano"
            )
        )

        assertTrue(resultado)
        assertEquals(
            "987654321",
            repositorio.obtenerCliente(cliente.id)?.telefono
        )
        assertEquals(
            "Talcahuano",
            repositorio.obtenerCliente(cliente.id)?.direccion
        )
    }

    @Test
    fun eliminarCliente_borraElRegistro() {
        val repositorio = RepositorioClientes()

        val cliente = repositorio.agregarCliente(
            "Ana", "912345678", "Concepción"
        )

        assertTrue(repositorio.eliminarCliente(cliente.id))
        assertNull(repositorio.obtenerCliente(cliente.id))
        assertTrue(repositorio.obtenerClientes().isEmpty())
    }

    @Test
    fun buscarClientes_encuentraCoincidencias() {
        val repositorio = RepositorioClientes()

        repositorio.agregarCliente("Camila", "911111111", "Concepción")
        repositorio.agregarCliente("Felipe", "922222222", "Penco")

        val resultados = repositorio.buscarClientes("cami")

        assertEquals(1, resultados.size)
        assertEquals("Camila", resultados.first().nombre)
    }

    @Test(expected = IllegalArgumentException::class)
    fun agregarCliente_rechazaNombreVacio() {
        val repositorio = RepositorioClientes()

        repositorio.agregarCliente(
            nombre = "",
            telefono = "912345678",
            direccion = "Concepción"
        )
    }
}
