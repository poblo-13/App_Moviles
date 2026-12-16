
package com.example.pizzeriaapp

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

import com.example.pizzeriaapp.model.pizzeria.RepositorioClientesRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioPedidosRoom
import com.example.pizzeriaapp.model.pizzeria.RepositorioRepartidoresRoom
import com.example.pizzeriaapp.model.pizzeria.database.PizzeriaDatabase

import com.example.pizzeriaapp.ui.pizzeria.ClientesViewModel
import com.example.pizzeriaapp.ui.pizzeria.PantallaClientes
import com.example.pizzeriaapp.ui.pizzeria.PantallaPedidos
import com.example.pizzeriaapp.ui.pizzeria.PedidosViewModel
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme

class MainActivity : ComponentActivity() {

    // BASE DE DATOS ROOM
    private val database: PizzeriaDatabase by lazy {
        PizzeriaDatabase.obtenerInstancia(applicationContext)
    }

    // REPOSITORIOS
    private val repositorioClientes by lazy {
        RepositorioClientesRoom(database.clienteDao())
    }

    private val repositorioPedidos by lazy {
        RepositorioPedidosRoom(database)
    }

    private val repositorioRepartidores by lazy {
        RepositorioRepartidoresRoom(database.repartidorDao())
    }

    // FACTORY PARA LOS VIEWMODELS
    private val viewModelFactory = object : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            return when (modelClass) {

                ClientesViewModel::class.java -> {
                    ClientesViewModel(
                        repositorioClientes
                    ) as T
                }

                PedidosViewModel::class.java -> {
                    PedidosViewModel(
                        repositorioPedidos,
                        repositorioClientes,
                        repositorioRepartidores
                    ) as T
                }

                else -> {
                    throw IllegalArgumentException(
                        "ViewModel no reconocido: ${modelClass.name}"
                    )
                }
            }
        }
    }

    // VIEWMODEL DE CLIENTES
    private val clientesViewModel: ClientesViewModel by lazy {
        ViewModelProvider(
            this,
            viewModelFactory
        )[ClientesViewModel::class.java]
    }

    // VIEWMODEL DE PEDIDOS
    private val pedidosViewModel: PedidosViewModel by lazy {
        ViewModelProvider(
            this,
            viewModelFactory
        )[PedidosViewModel::class.java]
    }

    // RECEIVER DE MODO AVIÓN
    private val estadoModoAvion = mutableStateOf<Boolean?>(null)

    private val modoAvionReceiver = ModoAvionReceiver { activado ->
        estadoModoAvion.value = activado
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Registrar BroadcastReceiver.
        val filtro = IntentFilter(
            Intent.ACTION_AIRPLANE_MODE_CHANGED
        )

        ContextCompat.registerReceiver(
            this,
            modoAvionReceiver,
            filtro,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        setContent {

            PizzeriaAppTheme {

                // 0 = Clientes, 1 = Pedidos
                var pantallaActual by rememberSaveable {
                    mutableStateOf(0)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),

                    // NAVEGACIÓN INFERIOR
                    bottomBar = {

                        NavigationBar {

                            NavigationBarItem(
                                selected = pantallaActual == 0,
                                onClick = {
                                    pantallaActual = 0
                                },
                                icon = {
                                    Text("👥")
                                },
                                label = {
                                    Text("Clientes")
                                }
                            )

                            NavigationBarItem(
                                selected = pantallaActual == 1,
                                onClick = {
                                    pantallaActual = 1
                                },
                                icon = {
                                    Text("🍕")
                                },
                                label = {
                                    Text("Pedidos")
                                }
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

                            0 -> {
                                PantallaClientes(
                                    viewModel = clientesViewModel
                                )
                            }

                            1 -> {
                                PantallaPedidos(
                                    viewModel = pedidosViewModel
                                )
                            }
                        }
                    }
                }

                // ALERTA DE MODO AVIÓN
                estadoModoAvion.value?.let { activado ->

                    AlertDialog(
                        onDismissRequest = {
                            estadoModoAvion.value = null
                        },

                        title = {
                            Text("Evento de Android detectado")
                        },

                        text = {
                            Text(
                                if (activado) {
                                    "Se ha activado el modo avión."
                                } else {
                                    "Se ha desactivado el modo avión."
                                }
                            )
                        },

                        confirmButton = {

                            TextButton(
                                onClick = {
                                    estadoModoAvion.value = null
                                }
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
