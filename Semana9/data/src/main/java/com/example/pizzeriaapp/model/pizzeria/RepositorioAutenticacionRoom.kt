package com.example.pizzeriaapp.model.pizzeria

import android.util.Base64
import android.util.Patterns
import com.example.pizzeriaapp.model.pizzeria.database.UsuarioDao
import com.example.pizzeriaapp.model.pizzeria.database.UsuarioEntity
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Datos públicos de la cuenta: nunca exponemos hashes ni salts a la interfaz.
data class UsuarioSesion(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String,
    val clienteId: Int?
)

data class ResultadoRegistro(
    val usuario: UsuarioSesion,
    val codigoRecuperacion: String
)

class RepositorioAutenticacionRoom(
    private val usuarioDao: UsuarioDao
) {
    private val aleatorio = SecureRandom()

    // Crea una cuenta y devuelve el código de recuperación para mostrarlo UNA vez.
    suspend fun registrar(
        nombre: String,
        correo: String,
        contrasena: String
    ): ResultadoRegistro = withContext(Dispatchers.Default) {
        val nombreLimpio = nombre.trim()
        val correoLimpio = normalizarCorreo(correo)

        require(nombreLimpio.length >= 2) {
            "El nombre debe tener al menos 2 caracteres"
        }
        require(Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches()) {
            "Ingresa un correo electrónico válido"
        }
        validarContrasena(contrasena)
        require(usuarioDao.obtenerPorCorreo(correoLimpio) == null) {
            "Este correo ya está registrado"
        }

        val (contrasenaHash, contrasenaSalt) = crearHash(contrasena)
        val codigoRecuperacion = generarCodigoRecuperacion()
        val (recuperacionHash, recuperacionSalt) = crearHash(
            normalizarCodigo(codigoRecuperacion)
        )

        // Solo para el prototipo local: la primera cuenta será administradora.
        val rol = if (usuarioDao.contarUsuarios() == 0) "ADMIN" else "CLIENTE"

        val id = usuarioDao.insertarUsuario(
            UsuarioEntity(
                nombre = nombreLimpio,
                correo = correoLimpio,
                contrasenaHash = contrasenaHash,
                contrasenaSalt = contrasenaSalt,
                recuperacionHash = recuperacionHash,
                recuperacionSalt = recuperacionSalt,
                rol = rol
            )
        )
        require(id > 0) { "Este correo ya está registrado" }

        ResultadoRegistro(
            usuario = UsuarioSesion(
                id = id.toInt(),
                nombre = nombreLimpio,
                correo = correoLimpio,
                rol = rol,
                clienteId = null
            ),
            codigoRecuperacion = codigoRecuperacion
        )
    }

    // Devuelve null ante credenciales incorrectas, sin revelar cuál falló.
    suspend fun iniciarSesion(
        correo: String,
        contrasena: String
    ): UsuarioSesion? = withContext(Dispatchers.Default) {
        val usuario = usuarioDao.obtenerPorCorreo(normalizarCorreo(correo))
            ?: return@withContext null

        if (!verificarHash(contrasena, usuario.contrasenaHash, usuario.contrasenaSalt)) {
            return@withContext null
        }
        usuario.aSesion()
    }

    // El código anterior se invalida tras cambiar la contraseña.
    // Devuelve el nuevo código para que el usuario lo guarde; null si no coincide.
    suspend fun recuperarConCodigo(
        correo: String,
        codigoRecuperacion: String,
        nuevaContrasena: String
    ): String? = withContext(Dispatchers.Default) {
        validarContrasena(nuevaContrasena)
        val usuario = usuarioDao.obtenerPorCorreo(normalizarCorreo(correo))
            ?: return@withContext null

        if (!verificarHash(
                normalizarCodigo(codigoRecuperacion),
                usuario.recuperacionHash,
                usuario.recuperacionSalt
            )
        ) {
            return@withContext null
        }

        val (nuevoHash, nuevoSalt) = crearHash(nuevaContrasena)
        val nuevoCodigo = generarCodigoRecuperacion()
        val (nuevoHashRecuperacion, nuevoSaltRecuperacion) = crearHash(
            normalizarCodigo(nuevoCodigo)
        )

        val modificados = usuarioDao.actualizarCredenciales(
            usuarioId = usuario.id,
            contrasenaHash = nuevoHash,
            contrasenaSalt = nuevoSalt,
            recuperacionHash = nuevoHashRecuperacion,
            recuperacionSalt = nuevoSaltRecuperacion
        )
        if (modificados > 0) nuevoCodigo else null
    }


    // Consultar cuentas CLIENTE pendientes de vinculación.
    suspend fun obtenerClientesSinVincular(
        administrador: UsuarioSesion
    ): List<UsuarioSesion> = withContext(Dispatchers.IO) {

        require(administrador.rol == "ADMIN") {
            "Solo un administrador puede consultar estas cuentas"
        }

        usuarioDao.obtenerClientesSinVincular()
            .map { usuario -> usuario.aSesion() }
    }

    // Vincular una cuenta de usuario con un cliente existente.
    suspend fun vincularCliente(
        administrador: UsuarioSesion,
        usuarioId: Int,
        clienteId: Int
    ): Boolean = withContext(Dispatchers.IO) {

        require(administrador.rol == "ADMIN") {
            "Solo un administrador puede vincular cuentas"
        }

        require(usuarioId > 0 && clienteId > 0) {
            "Selecciona una cuenta y un cliente válidos"
        }

        usuarioDao.vincularCliente(
            adminId = administrador.id,
            usuarioId = usuarioId,
            clienteId = clienteId
        ) == 1
    }

    private fun normalizarCorreo(correo: String): String =
        correo.trim().lowercase(Locale.ROOT)

    private fun normalizarCodigo(codigo: String): String =
        codigo.trim().replace("-", "").replace(" ", "").uppercase(Locale.ROOT)

    private fun validarContrasena(contrasena: String) {
        require(contrasena.length >= 8 &&
                contrasena.any { it.isLetter() } &&
                contrasena.any { it.isDigit() }
        ) {
            "La contraseña debe tener al menos 8 caracteres, una letra y un número"
        }
    }

    private fun generarCodigoRecuperacion(): String {
        val alfabeto = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val codigo = buildString {
            repeat(20) { append(alfabeto[aleatorio.nextInt(alfabeto.length)]) }
        }
        return codigo.chunked(5).joinToString("-")
    }

    private fun crearHash(secreto: String): Pair<String, String> {
        val salt = ByteArray(16).also { aleatorio.nextBytes(it) }
        val hash = derivarClave(secreto, salt)
        return Base64.encodeToString(hash, Base64.NO_WRAP) to
                Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    private fun verificarHash(
        secreto: String,
        hashGuardado: String,
        saltGuardado: String
    ): Boolean {
        val hash = Base64.decode(hashGuardado, Base64.NO_WRAP)
        val salt = Base64.decode(saltGuardado, Base64.NO_WRAP)
        return MessageDigest.isEqual(hash, derivarClave(secreto, salt))
    }

    private fun derivarClave(secreto: String, salt: ByteArray): ByteArray {
        // PBKDF2-HMAC-SHA1 está disponible desde API 10; el proyecto usa minSdk 24.
        // SHA-1 se utiliza aquí como HMAC dentro de PBKDF2, no como hash directo.
        val especificacion = PBEKeySpec(secreto.toCharArray(), salt, 210_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(especificacion).encoded
        } finally {
            especificacion.clearPassword()
        }
    }

    private fun UsuarioEntity.aSesion() = UsuarioSesion(
        id = id,
        nombre = nombre,
        correo = correo,
        rol = rol,
        clienteId = clienteId
    )
}
