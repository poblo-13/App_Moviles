
package com.example.pizzeriaapp

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class NotificacionesConsultaService : Service() {

    companion object {
        const val EXTRA_CONSULTA_ID = "consulta_id"
        const val EXTRA_ESTADO = "estado_consulta"
        private const val CANAL_ID = "consultas_veterinarias"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        val consultaId = intent?.getIntExtra(
            EXTRA_CONSULTA_ID, -1
        ) ?: -1

        val estado = intent?.getStringExtra(EXTRA_ESTADO)

        if (
            consultaId > 0 &&
            estado in listOf(
                "En atención",
                "Finalizada",
                "Cancelada"
            )
        ) {
            crearCanalNotificaciones()

            val permisoOtorgado =
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED

            if (permisoOtorgado) {
                val notificacion = NotificationCompat.Builder(
                    this,
                    CANAL_ID
                )
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle("Consulta veterinaria #$consultaId")
                    .setContentText("Estado actualizado: $estado")
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .build()

                val administrador = getSystemService(
                    NotificationManager::class.java
                )

                administrador.notify(
                    consultaId,
                    notificacion
                )
            }
        }

        stopSelf(startId)
        return START_NOT_STICKY
    }

    private fun crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                "Consultas veterinarias",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            canal.description =
                "Notificaciones de estados de consultas veterinarias"

            val administrador = getSystemService(
                NotificationManager::class.java
            )

            administrador.createNotificationChannel(canal)
        }
    }
}
