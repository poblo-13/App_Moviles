
package com.example.pizzeriaapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.pizzeriaapp.ui.ConsultasUiState
import com.example.pizzeriaapp.ui.ConsultasViewModel
import com.example.pizzeriaapp.ui.FormularioConsulta
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import java.util.concurrent.TimeUnit

class ConsultasActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            PizzeriaAppTheme {

                val consultasViewModel: ConsultasViewModel = viewModel()

                val estado by consultasViewModel.uiState.observeAsState(
                    ConsultasUiState()
                )

                // Solicitar permiso para notificaciones en Android 13+.
                val permisoLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { }

                LaunchedEffect(Unit) {
                    consultasViewModel.cargarDatos()

                    if (
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                            this@ConsultasActivity,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        permisoLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        item {
                            Text(
                                text = "Consultas veterinarias",
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }

                        item {
                            OutlinedButton(
                                onClick = { finish() }
                            ) {
                                Text("Volver al inicio")
                            }
                        }

                        item {
                            FormularioConsulta(
                                viewModel = consultasViewModel,
                                onConsultaRegistrada = {},
                                mostrarListado = false
                            )
                        }

                        item {
                            HorizontalDivider()
                        }

                        item {
                            Text(
                                text = "Consultas registradas",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        if (estado.consultas.isEmpty()) {
                            item {
                                Text(
                                    "Todavía no existen consultas veterinarias."
                                )
                            }
                        }

                        items(
                            items = estado.consultas,
                            key = { consulta -> consulta.id }
                        ) { consulta ->

                            val nombreMascota =
                                estado.mascotas.firstOrNull {
                                    it.id == consulta.mascotaId
                                }?.nombre ?: "Mascota no encontrada"

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {

                                    Text(
                                        text = "Consulta #${consulta.id}",
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text("Mascota: $nombreMascota")
                                    Text("Motivo: ${consulta.motivo}")
                                    Text("Fecha: ${consulta.fecha}")
                                    Text("Estado: ${consulta.estado}")

                                    // Intent implícito para compartir.
                                    OutlinedButton(
                                        onClick = {
                                            compartirConsulta(
                                                consultaId = consulta.id,
                                                fecha = consulta.fecha.toString(),
                                                estado = consulta.estado
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Compartir consulta")
                                    }

                                    // Acciones según el estado.
                                    when (consulta.estado) {

                                        "Pendiente" -> {
                                            Row(
                                                horizontalArrangement =
                                                    Arrangement.spacedBy(8.dp)
                                            ) {

                                                Button(
                                                    onClick = {
                                                        val actualizado =
                                                            consultasViewModel
                                                                .actualizarEstadoConsulta(
                                                                    consulta.id,
                                                                    "En atención"
                                                                )

                                                        if (actualizado) {
                                                            notificarCambio(
                                                                consulta.id,
                                                                "En atención"
                                                            )

                                                            programarRecordatorio(
                                                                consulta.id
                                                            )
                                                        }
                                                    }
                                                ) {
                                                    Text("Iniciar")
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        val actualizado =
                                                            consultasViewModel
                                                                .actualizarEstadoConsulta(
                                                                    consulta.id,
                                                                    "Cancelada"
                                                                )

                                                        if (actualizado) {
                                                            notificarCambio(
                                                                consulta.id,
                                                                "Cancelada"
                                                            )

                                                            cancelarRecordatorio(
                                                                consulta.id
                                                            )
                                                        }
                                                    }
                                                ) {
                                                    Text("Cancelar")
                                                }
                                            }
                                        }

                                        "En atención" -> {
                                            Row(
                                                horizontalArrangement =
                                                    Arrangement.spacedBy(8.dp)
                                            ) {

                                                Button(
                                                    onClick = {
                                                        val actualizado =
                                                            consultasViewModel
                                                                .actualizarEstadoConsulta(
                                                                    consulta.id,
                                                                    "Finalizada"
                                                                )

                                                        if (actualizado) {
                                                            notificarCambio(
                                                                consulta.id,
                                                                "Finalizada"
                                                            )

                                                            cancelarRecordatorio(
                                                                consulta.id
                                                            )
                                                        }
                                                    }
                                                ) {
                                                    Text("Finalizar")
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        val actualizado =
                                                            consultasViewModel
                                                                .actualizarEstadoConsulta(
                                                                    consulta.id,
                                                                    "Cancelada"
                                                                )

                                                        if (actualizado) {
                                                            notificarCambio(
                                                                consulta.id,
                                                                "Cancelada"
                                                            )

                                                            cancelarRecordatorio(
                                                                consulta.id
                                                            )
                                                        }
                                                    }
                                                ) {
                                                    Text("Cancelar")
                                                }
                                            }
                                        }

                                        "Finalizada" -> {
                                            Text("Atención completada")
                                        }

                                        "Cancelada" -> {
                                            Text("Consulta cancelada")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // SERVICE: notificación inmediata al cambiar un estado.
    private fun notificarCambio(
        consultaId: Int,
        nuevoEstado: String
    ) {
        val intent = Intent(
            this,
            NotificacionesConsultaService::class.java
        ).apply {
            putExtra(
                NotificacionesConsultaService.EXTRA_CONSULTA_ID,
                consultaId
            )

            putExtra(
                NotificacionesConsultaService.EXTRA_ESTADO,
                nuevoEstado
            )
        }

        startService(intent)
    }

    // WORKMANAGER: programa un recordatorio de seguimiento.
    private fun programarRecordatorio(consultaId: Int) {

        val solicitud =
            OneTimeWorkRequestBuilder<RecordatorioConsultaWorker>()
                .setInitialDelay(2, TimeUnit.MINUTES)
                .setInputData(
                    workDataOf(
                        RecordatorioConsultaWorker.KEY_CONSULTA_ID to consultaId
                    )
                )
                .build()

        WorkManager.getInstance(applicationContext)
            .enqueueUniqueWork(
                "recordatorio_consulta_$consultaId",
                ExistingWorkPolicy.REPLACE,
                solicitud
            )
    }

    // WORKMANAGER: cancela el recordatorio pendiente.
    private fun cancelarRecordatorio(consultaId: Int) {

        WorkManager.getInstance(applicationContext)
            .cancelUniqueWork(
                "recordatorio_consulta_$consultaId"
            )
    }

    // INTENT IMPLÍCITO: compartir resumen de la consulta.
    private fun compartirConsulta(
        consultaId: Int,
        fecha: String,
        estado: String
    ) {
        val resumen = """
            Gestión Veterinaria
            Consulta #$consultaId
            Fecha: $fecha
            Estado: $estado
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, resumen)
        }

        startActivity(
            Intent.createChooser(
                intent,
                "Compartir resumen de consulta"
            )
        )
    }
}
