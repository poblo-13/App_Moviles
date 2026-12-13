
package com.example.pizzeriaapp

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.ui.InicioViewModel
import com.example.pizzeriaapp.ui.PantallaVeterinaria
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme

class MainActivity : ComponentActivity() {

    private val inicioViewModel: InicioViewModel by lazy {
        ViewModelProvider(this)[InicioViewModel::class.java]
    }

    private val estadoModoAvion = mutableStateOf<Boolean?>(null)

    private val modoAvionReceiver = ModoAvionReceiver { activado ->
        estadoModoAvion.value = activado
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Escuchar cambios del modo avión mientras exista esta Activity.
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

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    PantallaVeterinaria(
                        modifier = Modifier.padding(innerPadding),
                        inicioViewModel = inicioViewModel,
                        onAbrirConsultas = {
                            val intent = Intent(
                                this@MainActivity,
                                ConsultasActivity::class.java
                            )
                            startActivity(intent)
                        }
                    )
                }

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

    override fun onResume() {
        super.onResume()
        inicioViewModel.actualizarResumen()
    }

    override fun onDestroy() {
        unregisterReceiver(modoAvionReceiver)
        super.onDestroy()
    }
}
