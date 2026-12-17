package com.example.pizzeriaapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.model.pizzeria.RepositorioAutenticacionRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioClientesRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioPedidosRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioRepartidoresRoom
import com.example.pizzeriaapp.model.pizzeria.database.PizzeriaDatabase
import com.example.pizzeriaapp.ui.pizzeria.AutenticacionViewModel
import com.example.pizzeriaapp.ui.pizzeria.ClientesViewModel
import com.example.pizzeriaapp.ui.pizzeria.PantallaAutenticacion
import com.example.pizzeriaapp.ui.pizzeria.PantallaClientes
import com.example.pizzeriaapp.ui.pizzeria.PantallaPedidos
import com.example.pizzeriaapp.ui.pizzeria.PantallaRepartidores
import com.example.pizzeriaapp.ui.pizzeria.PedidosViewModel
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme

class MainActivity : ComponentActivity() {

    // Base Room: conserva los clientes, pedidos e historiales existentes.
    private val database: PizzeriaDatabase by lazy {
        PizzeriaDatabase.obtenerInstancia(applicationContext)
    }

    private val repositorioClientes by lazy {
        RepositorioClientesRoom(database.clienteDao())
    }

    private val repositorioPedidos by lazy {
        RepositorioPedidosRoom(database)
    }

    private val repositorioRepartidores by lazy {
        RepositorioRepartidoresRoom(database.repartidorDao())
    }

    private val repositorioAutenticacion by lazy {
        RepositorioAutenticacionRoom(database.usuarioDao())
    }

    // Los tres ViewModels se comparten durante la vida de esta actividad.
    private val viewModelFactory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return when (modelClass) {
                ClientesViewModel::class.java ->
                    ClientesViewModel(repositorioClientes) as T

                PedidosViewModel::class.java ->
                    PedidosViewModel(
                        repositorioPedidos,
                        repositorioClientes,
                        repositorioRepartidores
                    ) as T

                AutenticacionViewModel::class.java ->
                    AutenticacionViewModel(repositorioAutenticacion) as T

                else -> throw IllegalArgumentException(
                    "ViewModel no reconocido: ${modelClass.name}"
                )
            }
        }
    }

    private val clientesViewModel: ClientesViewModel by lazy {
        ViewModelProvider(this, viewModelFactory)[ClientesViewModel::class.java]
    }

    private val pedidosViewModel: PedidosViewModel by lazy {
        ViewModelProvider(this, viewModelFactory)[PedidosViewModel::class.java]
    }

    private val autenticacionViewModel: AutenticacionViewModel by lazy {
        ViewModelProvider(this, viewModelFactory)[AutenticacionViewModel::class.java]
    }

    // Mantener la funcionalidad previa del receptor de modo avión.
    private val estadoModoAvion = mutableStateOf<Boolean?>(null)

    private val modoAvionReceiver = ModoAvionReceiver { activado ->
        estadoModoAvion.value = activado
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificadorPedidos.crearCanal(this)

        ContextCompat.registerReceiver(
            this,
            modoAvionReceiver,
            IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        setContent {
            PizzeriaAppTheme {
                var pantallaActual by rememberSaveable { mutableStateOf(0) }

                // Solicitar permiso solo al entrar en Pedidos por primera vez.
                // En Android 12 y anteriores este permiso no es necesario.
                var permisoSolicitado by rememberSaveable { mutableStateOf(false) }
                val lanzadorPermiso = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { _ ->
                    // Si se rechaza, los pedidos siguen funcionando sin notificaciones.
                }

                val usuario = autenticacionViewModel.usuarioActual

                LaunchedEffect(usuario?.rol, pantallaActual) {
                    if (usuario?.rol == "ADMIN" &&
                        pantallaActual == 1 &&
                        !permisoSolicitado &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                            this@MainActivity,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        permisoSolicitado = true
                        lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                val codigoPendiente =
                    autenticacionViewModel.codigoRecuperacionPendiente

                // Es indispensable mantener visible la pantalla de registro
                // hasta que se guarde el código de recuperación mostrado una vez.
                if (usuario == null || codigoPendiente != null) {
                    PantallaAutenticacion(viewModel = autenticacionViewModel)
                } else if (usuario.rol == "ADMIN") {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "🍕 Pizzería EFT",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Hola, ${usuario.nombre}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                TextButton(onClick = {
                                    pantallaActual = 0
                                    autenticacionViewModel.cerrarSesion()
                                }) {
                                    Text("Salir")
                                }
                            }
                        },
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = pantallaActual == 0,
                                    onClick = { pantallaActual = 0 },
                                    icon = { Text("👥") },
                                    label = { Text("Clientes") }
                                )
                                NavigationBarItem(
                                    selected = pantallaActual == 1,
                                    onClick = { pantallaActual = 1 },
                                    icon = { Text("🍕") },
                                    label = { Text("Pedidos") }
                                )
                                NavigationBarItem(
                                    selected = pantallaActual == 2,
                                    onClick = { pantallaActual = 2 },
                                    icon = { Text("🛵") },
                                    label = { Text("Repartidores") }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (pantallaActual) {
                                0 -> PantallaClientes(viewModel = clientesViewModel)
                                1 -> PantallaPedidos(
                                    viewModel = pedidosViewModel,
                                    onEstadoActualizado = { pedido, nuevoEstado ->
                                        NotificadorPedidos.notificarCambio(
                                            context = this@MainActivity,
                                            pedidoId = pedido.id,
                                            tipoPizza = pedido.tipoPizza,
                                            nuevoEstado = nuevoEstado
                                        )
                                    }
                                )
                                2 -> PantallaRepartidores(viewModel = pedidosViewModel)
                            }
                        }
                    }
                } else {
                    // Las cuentas CLIENTE NO deben acceder al panel administrativo.
                    // El portal personal se incorporará en una etapa posterior.
                    Scaffold(
                        topBar = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🍕 Mi pizzería",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                TextButton(
                                    onClick = autenticacionViewModel::cerrarSesion
                                ) {
                                    Text("Salir")
                                }
                            }
                        }
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "¡Bienvenido, ${usuario.nombre}!",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text("Sesión iniciada como cliente.")
                            Text(
                                "El portal personal para consultar pedidos " +
                                    "y promociones estará disponible en la próxima etapa."
                            )
                        }
                    }
                }

                // Conservar el aviso de cambios del modo avión.
                estadoModoAvion.value?.let { activado ->
                    AlertDialog(
                        onDismissRequest = { estadoModoAvion.value = null },
                        title = { Text("Evento de Android detectado") },
                        text = {
                            Text(
                                if (activado) "Se ha activado el modo avión."
                                else "Se ha desactivado el modo avión."
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = { estadoModoAvion.value = null }
                            ) {
                                Text("Entendido")
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        unregisterReceiver(modoAvionReceiver)
        super.onDestroy()
    }
}
