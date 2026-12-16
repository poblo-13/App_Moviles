package com.example.pizzeriaapp.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun nombreValido() {
        assertTrue(Validaciones.nombreValido("Juan Pérez"))
        assertTrue(Validaciones.nombreValido("Ana"))

        assertFalse(Validaciones.nombreValido(""))
        assertFalse(Validaciones.nombreValido("A"))
    }

    @Test
    fun correoValido() {
        assertTrue(
            Validaciones.correoValido("juan@ejemplo.com")
        )

        assertFalse(
            Validaciones.correoValido("juan@")
        )

        assertFalse(
            Validaciones.correoValido("correo-invalido")
        )
    }

    @Test
    fun telefonoValido() {
        assertTrue(
            Validaciones.telefonoValido("+56912345678")
        )

        assertTrue(
            Validaciones.telefonoValido("912345678")
        )

        assertFalse(
            Validaciones.telefonoValido("123")
        )

        assertFalse(
            Validaciones.telefonoValido("telefono")
        )
    }

    @Test
    fun direccionValida() {
        assertTrue(
            Validaciones.direccionValida("Av. Los Carrera 123")
        )

        assertTrue(
            Validaciones.direccionValida("Concepción")
        )

        assertFalse(
            Validaciones.direccionValida("")
        )

        assertFalse(
            Validaciones.direccionValida("Av 2")
        )
    }
}