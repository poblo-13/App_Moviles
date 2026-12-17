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
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.remember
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
import com.example.pizzeriaapp.model.pizzeria.RepositorioPromocionesRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioRepartidoresRoom
import com.example.pizzeriaapp.model.pizzeria.database.PizzeriaDatabase
import com.example.pizzeriaapp.ui.pizzeria.AutenticacionViewModel
import com.example.pizzeriaapp.ui.pizzeria.ClientesViewModel
import com.example.pizzeriaapp.ui.pizzeria.PantallaAutenticacion
import com.example.pizzeriaapp.ui.pizzeria.PantallaClientes
import com.example.pizzeriaapp.ui.pizzeria.PantallaPedidos
import com.example.pizzeriaapp.ui.pizzeria.PantallaPortalCliente
import com.example.pizzeriaapp.ui.pizzeria.PantallaPromociones
import com.example.pizzeriaapp.ui.pizzeria.PantallaRepartidores
import com.example.pizzeriaapp.ui.pizzeria.PedidosViewModel
import com.example.pizzeriaapp.ui.pizzeria.PromocionesViewModel
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.pizzeria.PortalClienteViewModel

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

    private val repositorioPromociones by lazy {
        RepositorioPromocionesRoom(database.promocionDao())
    }

    // ViewModels administrativos compartidos durante la vida de esta actividad.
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

                PromocionesViewModel::class.java ->
                    PromocionesViewModel(repositorioPromociones) as T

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

    private val promocionesViewModel: PromocionesViewModel by lazy {
        ViewModelProvider(this, viewModelFactory)[PromocionesViewModel::class.java]
    }

    // Obtener el ViewModel asociado a una cuenta de cliente.
    private fun obtenerPortalClienteViewModel(
        usuarioId: Int,
        clienteId: Int
    ): PortalClienteViewModel {

        val fabricaPortal = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                require(modelClass == PortalClienteViewModel::class.java) {
                    "ViewModel no reconocido"
                }

                return PortalClienteViewModel(
                    clienteId = clienteId,
                    repositorioPedidos = repositorioPedidos,
                    repositorioPromociones = repositorioPromociones
                ) as T
            }
        }

        return ViewModelProvider(this, fabricaPortal)[
            "portal_cliente_${usuarioId}_$clienteId",
            PortalClienteViewModel::class.java
        ]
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
        NotificadorPromociones.crearCanal(this)

        ContextCompat.registerReceiver(
            this,
            modoAvionReceiver,
            IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        setContent {
            PizzeriaAppTheme {
                var pantallaActual by rememberSaveable { mutableStateOf(0) }

                // Solicitar permiso al entrar en Pedidos o Promociones por primera vez.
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
                        (pantallaActual == 1 || pantallaActual == 3) &&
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
                                        text = "Pizzería EFT",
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
                                    icon = { Text("📋") },
                                    label = { Text("Pedidos") }
                                )
                                NavigationBarItem(
                                    selected = pantallaActual == 2,
                                    onClick = { pantallaActual = 2 },
                                    icon = { Text("🛵") },
                                    label = { Text("Repartidores") }
                                )
                                NavigationBarItem(
                                    selected = pantallaActual == 3,
                                    onClick = { pantallaActual = 3 },
                                    icon = { Text("🏷️") },
                                    label = { Text("Promociones") }
                                )
                            }
                        }
                    ) { innerPadding ->
                        // Transición fade entre las cuatro pantallas administrativas.
                        Crossfade(
                            targetState = pantallaActual,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            animationSpec = tween(durationMillis = 280),
                            label = "Transición entre pestañas"
                        ) { pantalla ->
                            when (pantalla) {
                                0 -> PantallaClientes(
                                    viewModel = clientesViewModel,
                                    autenticacionViewModel = autenticacionViewModel
                                )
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
                                3 -> PantallaPromociones(
                                    viewModel = promocionesViewModel,
                                    onPromocionCreada = { promocionId, titulo, descripcion ->
                                        // Notificación local en este dispositivo tras guardar en Room.
                                        NotificadorPromociones.notificarPromocion(
                                            context = this@MainActivity,
                                            promocionId = promocionId,
                                            titulo = titulo,
                                            descripcion = descripcion
                                        )
                                    }
                                )
                            }
                        }
                    }
                } else {
                    // Las cuentas CLIENTE no acceden al panel administrativo.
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
                                    text = "Mi pizzería",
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
                        val clienteId = usuario.clienteId

                        if (clienteId != null) {
                            // Clave única por cuenta y cliente para aislar los datos en pantalla.
                            val portalViewModel = remember(usuario.id, clienteId) {
                                obtenerPortalClienteViewModel(
                                    usuarioId = usuario.id,
                                    clienteId = clienteId
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                PantallaPortalCliente(viewModel = portalViewModel)
                            }
                        } else {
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
                                Text(
                                    "Tu cuenta todavía no está vinculada " +
                                            "a un cliente de la pizzería."
                                )
                            }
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
