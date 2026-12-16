package com.example.pizzeriaapp.ui.pizzeria

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Pantallas de acceso, registro y recuperación de la pizzería.
 * El código de recuperación solo se muestra una vez y no se guarda en la UI.
 *
 * MainActivity decidirá cuándo mostrar esta pantalla según la sesión.
 */
@Composable
fun PantallaAutenticacion(
    viewModel: AutenticacionViewModel,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    // "acceso", "registro" o "recuperacion".
    var pantalla by rememberSaveable { mutableStateOf("acceso") }
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var repetirContrasena by remember { mutableStateOf("") }
    var codigoRecuperacion by remember { mutableStateOf("") }
    var nuevaContrasena by remember { mutableStateOf("") }
    var mostrarContrasena by rememberSaveable { mutableStateOf(false) }
    var mensajeLocal by rememberSaveable { mutableStateOf<String?>(null) }

    fun irA(destino: String) {
        pantalla = destino
        mensajeLocal = null
        viewModel.limpiarError()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "🍕 Pizzería EFT",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = when (pantalla) {
                "registro" -> "Crea tu cuenta para acceder a la pizzería."
                "recuperacion" -> "Recupera tu acceso con tu código personal."
                else -> "Inicia sesión para continuar."
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        when (pantalla) {
            "registro" -> {
                Text("Crear cuenta", style = MaterialTheme.typography.titleLarge)

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    enabled = !viewModel.procesando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo electrónico") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    enabled = !viewModel.procesando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it },
                    label = { Text("Contraseña") },
                    supportingText = { Text("Mínimo 8 caracteres, una letra y un número") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (mostrarContrasena) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    enabled = !viewModel.procesando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = repetirContrasena,
                    onValueChange = { repetirContrasena = it },
                    label = { Text("Confirmar contraseña") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (mostrarContrasena) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    enabled = !viewModel.procesando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                TextButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                    Text(if (mostrarContrasena) "Ocultar contraseñas" else "Mostrar contraseñas")
                }

                MostrarErroresAutenticacion(mensajeLocal, viewModel.mensajeError)

                Button(
                    onClick = {
                        mensajeLocal = null
                        if (contrasena != repetirContrasena) {
                            mensajeLocal = "Las contraseñas no coinciden"
                        } else {
                            scope.launch {
                                val correcto = viewModel.registrar(nombre, correo, contrasena)
                                if (correcto) {
                                    contrasena = ""
                                    repetirContrasena = ""
                                }
                            }
                        }
                    },
                    enabled = !viewModel.procesando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (viewModel.procesando) "Registrando..." else "Crear cuenta")
                }
                TextButton(onClick = { irA("acceso") }) {
                    Text("Ya tengo cuenta. Iniciar sesión")
                }
            }

            "recuperacion" -> {
                Text("Recuperar contraseña", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Necesitas el código que guardaste al registrar tu cuenta. " +
                            "No se enviarán correos de recuperación.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo electrónico") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    enabled = !viewModel.procesando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = codigoRecuperacion,
                    onValueChange = { codigoRecuperacion = it },
                    label = { Text("Código de recuperación") },
                    enabled = !viewModel.procesando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nuevaContrasena,
                    onValueChange = { nuevaContrasena = it },
                    label = { Text("Nueva contraseña") },
                    supportingText = { Text("Mínimo 8 caracteres, una letra y un número") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !viewModel.procesando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                MostrarErroresAutenticacion(mensajeLocal, viewModel.mensajeError)

                Button(
                    onClick = {
                        scope.launch {
                            val correcto = viewModel.recuperarConCodigo(
                                correo = correo,
                                codigoRecuperacion = codigoRecuperacion,
                                nuevaContrasena = nuevaContrasena
                            )
                            if (correcto) {
                                codigoRecuperacion = ""
                                nuevaContrasena = ""
                            }
                        }
                    },
                    enabled = !viewModel.procesando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (viewModel.procesando) "Actualizando..." else "Restablecer contraseña")
                }
                TextButton(onClick = { irA("acceso") }) {
                    Text("Volver a iniciar sesión")
                }
            }

            else -> {
                Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge)

                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo electrónico") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    enabled = !viewModel.procesando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it },
                    label = { Text("Contraseña") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (mostrarContrasena) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    enabled = !viewModel.procesando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                    Text(if (mostrarContrasena) "Ocultar contraseña" else "Mostrar contraseña")
                }

                MostrarErroresAutenticacion(mensajeLocal, viewModel.mensajeError)

                Button(
                    onClick = {
                        scope.launch {
                            val correcto = viewModel.iniciarSesion(correo, contrasena)
                            if (correcto) contrasena = ""
                        }
                    },
                    enabled = !viewModel.procesando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (viewModel.procesando) "Ingresando..." else "Ingresar")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { irA("registro") }) {
                        Text("Crear cuenta")
                    }
                    TextButton(onClick = { irA("recuperacion") }) {
                        Text("Olvidé mi contraseña")
                    }
                }
            }
        }
    }

    // Mostrar el código SOLO una vez y solicitar que se guarde antes de continuar.
    // MainActivity debe priorizar esta pantalla mientras exista un código pendiente.
    val nuevoCodigo = viewModel.codigoRecuperacionPendiente
    if (nuevoCodigo != null) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Guarda tu código de recuperación") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Es tu única copia. Guárdalo en un lugar seguro. " +
                                "Si lo pierdes, este prototipo no podrá recuperar tu cuenta."
                    )
                    Card(modifier = Modifier.fillMaxWidth()) {
                        SelectionContainer {
                            Text(
                                text = nuevoCodigo,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text("Puedes mantener presionado el código para copiarlo.")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.confirmarCodigoGuardado()
                        if (viewModel.usuarioActual == null) {
                            irA("acceso")
                        }
                    }
                ) {
                    Text("Ya guardé mi código")
                }
            }
        )
    }
}

@Composable
private fun MostrarErroresAutenticacion(
    mensajeLocal: String?,
    mensajeViewModel: String?
) {
    val mensaje = mensajeLocal ?: mensajeViewModel
    if (mensaje != null) {
        Text(
            text = mensaje,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
