package com.example.pizzeriaapp.ui.pizzeria

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.model.pizzeria.RepositorioAutenticacionRoom
import com.example.pizzeriaapp.model.pizzeria.UsuarioSesion
import kotlinx.coroutines.CancellationException

/**
 * Estado de autenticación para las pantallas de registro, acceso y recuperación.
 * La interfaz debe llamar las funciones suspend desde una corrutina.
 */
class AutenticacionViewModel(
    private val repositorioAutenticacion: RepositorioAutenticacionRoom
) : ViewModel() {

    var usuarioActual by mutableStateOf<UsuarioSesion?>(null)
        private set

    // Cuentas de clientes que todavía no están vinculadas.
    var cuentasSinVincular by mutableStateOf<List<UsuarioSesion>>(emptyList())
        private set

    var codigoRecuperacionPendiente by mutableStateOf<String?>(null)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var procesando by mutableStateOf(false)
        private set

    // Crear cuenta y mostrar una sola vez el código que deberá guardar el usuario.
    suspend fun registrar(
        nombre: String,
        correo: String,
        contrasena: String
    ): Boolean = ejecutarOperacion("No se pudo registrar la cuenta") {
        val resultado = repositorioAutenticacion.registrar(
            nombre = nombre,
            correo = correo,
            contrasena = contrasena
        )
        usuarioActual = resultado.usuario
        codigoRecuperacionPendiente = resultado.codigoRecuperacion
        true
    }

    // Ingresar con el correo y la contraseña ya registrados.
    suspend fun iniciarSesion(
        correo: String,
        contrasena: String
    ): Boolean = ejecutarOperacion("No se pudo iniciar sesión") {
        val usuario = repositorioAutenticacion.iniciarSesion(correo, contrasena)
        if (usuario == null) {
            mensajeError = "Correo o contraseña incorrectos"
            false
        } else {
            usuarioActual = usuario
            codigoRecuperacionPendiente = null
            true
        }
    }

    // Recuperar acceso con el código original y generar uno nuevo.
    suspend fun recuperarConCodigo(
        correo: String,
        codigoRecuperacion: String,
        nuevaContrasena: String
    ): Boolean = ejecutarOperacion("No se pudo recuperar la cuenta") {
        val nuevoCodigo = repositorioAutenticacion.recuperarConCodigo(
            correo = correo,
            codigoRecuperacion = codigoRecuperacion,
            nuevaContrasena = nuevaContrasena
        )
        if (nuevoCodigo == null) {
            mensajeError = "Correo o código de recuperación incorrectos"
            false
        } else {
            codigoRecuperacionPendiente = nuevoCodigo
            true
        }
    }

    // Ocultar definitivamente el código después de que el usuario lo guarde.
    fun confirmarCodigoGuardado() {
        codigoRecuperacionPendiente = null
    }

    fun cerrarSesion() {
        if (procesando) return
        usuarioActual = null
        codigoRecuperacionPendiente = null
        mensajeError = null
    }


    // Cargar las cuentas pendientes de vinculación.
    suspend fun cargarCuentasSinVincular(): Boolean = ejecutarOperacion(
        "No se pudieron cargar las cuentas pendientes"
    ) {
        val administrador = usuarioActual
            ?: throw IllegalArgumentException(
                "Debes iniciar sesión"
            )

        cuentasSinVincular =
            repositorioAutenticacion.obtenerClientesSinVincular(
                administrador
            )

        true
    }

    // Vincular una cuenta CLIENTE con un cliente existente.
    suspend fun vincularCliente(
        usuarioId: Int,
        clienteId: Int
    ): Boolean = ejecutarOperacion(
        "No se pudo vincular la cuenta con el cliente"
    ) {
        val administrador = usuarioActual
            ?: throw IllegalArgumentException(
                "Debes iniciar sesión"
            )

        require(administrador.rol == "ADMIN") {
            "Solo un administrador puede vincular cuentas"
        }

        repositorioAutenticacion.vincularCliente(
            administrador = administrador,
            usuarioId = usuarioId,
            clienteId = clienteId
        )
    }

    fun limpiarError() {
        mensajeError = null
    }

    private suspend fun ejecutarOperacion(
        mensajePredeterminado: String,
        operacion: suspend () -> Boolean
    ): Boolean {
        if (procesando) return false

        procesando = true
        mensajeError = null

        return try {
            val resultado = operacion()
            if (!resultado && mensajeError == null) {
                mensajeError = mensajePredeterminado
            }
            resultado
        } catch (error: CancellationException) {
            throw error
        } catch (error: IllegalArgumentException) {
            mensajeError = error.message ?: "Revisa los datos ingresados"
            false
        } catch (error: Exception) {
            mensajeError = mensajePredeterminado
            false
        } finally {
            procesando = false
        }
    }
}
