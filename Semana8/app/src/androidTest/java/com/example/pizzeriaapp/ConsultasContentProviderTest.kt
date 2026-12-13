package com.example.pizzeriaapp

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pizzeriaapp.model.ContenedorVeterinaria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ConsultasContentProviderTest {

    @Test
    fun consultaRegistradaSePuedeLeerConContentResolver() {

        val duenos = ContenedorVeterinaria.duenos
        val mascotas = ContenedorVeterinaria.mascotas
        val consultas = ContenedorVeterinaria.consultas

        // Crear datos ficticios para la prueba.
        val correo = "prueba${System.nanoTime()}@ejemplo.com"

        assertTrue(
            duenos.registrarDueno(
                nombre = "Persona de Prueba",
                telefono = "+56912345678",
                correo = correo,
                direccion = "Calle Prueba 123"
            )
        )

        val duenoId = duenos.obtenerDuenos().last().id

        assertTrue(
            mascotas.registrarMascota(
                nombre = "Mascota Prueba",
                especie = "Gato",
                edad = 3,
                duenoId = duenoId
            )
        )

        val mascotaId = mascotas.obtenerMascotas().last().id

        assertTrue(
            consultas.registrarConsulta(
                mascotaId = mascotaId,
                motivo = "Control veterinario general"
            )
        )

        val consultaId = consultas.obtenerConsultas().last().id

        // Obtener el contexto de la aplicación.
        val contexto =
            InstrumentationRegistry.getInstrumentation().targetContext

        // Construir la URI de la consulta registrada.
        val uri = Uri.withAppendedPath(
            ConsultasContentProvider.CONTENT_URI,
            consultaId.toString()
        )

        // PRUEBA 1: Leer una consulta pendiente.
        val cursor = contexto.contentResolver.query(
            uri,
            arrayOf("_id", "fecha", "estado"),
            null,
            null,
            null
        )

        assertNotNull(cursor)

        cursor!!.use {

            assertTrue(it.moveToFirst())
            assertEquals(1, it.count)

            assertEquals(
                consultaId,
                it.getInt(it.getColumnIndexOrThrow("_id"))
            )

            assertTrue(
                it.getString(
                    it.getColumnIndexOrThrow("fecha")
                ).isNotBlank()
            )

            assertEquals(
                "Pendiente",
                it.getString(it.getColumnIndexOrThrow("estado"))
            )

            assertEquals(3, it.columnCount)
        }

        // PRUEBA 2: Cambiar el estado a "En atención".
        assertTrue(
            consultas.actualizarEstadoConsulta(
                consultaId,
                "En atención"
            )
        )

        contexto.contentResolver.query(
            uri,
            arrayOf("_id", "estado"),
            null,
            null,
            null
        )!!.use { resultado ->

            assertTrue(resultado.moveToFirst())

            assertEquals(
                "En atención",
                resultado.getString(
                    resultado.getColumnIndexOrThrow("estado")
                )
            )
        }

        // PRUEBA 3: Finalizar la consulta.
        assertTrue(
            consultas.actualizarEstadoConsulta(
                consultaId,
                "Finalizada"
            )
        )

        contexto.contentResolver.query(
            uri,
            arrayOf("_id", "estado"),
            null,
            null,
            null
        )!!.use { resultado ->

            assertTrue(resultado.moveToFirst())

            assertEquals(
                "Finalizada",
                resultado.getString(
                    resultado.getColumnIndexOrThrow("estado")
                )
            )
        }
    }
}
