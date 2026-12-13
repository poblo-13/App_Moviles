
package com.example.pizzeriaapp

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class RecordatorioConsultaWorker(
    appContext: Context,
    workerParameters: WorkerParameters
) : Worker(appContext, workerParameters) {

    companion object {
        const val KEY_CONSULTA_ID = "consulta_id"

        private const val CANAL_ID =
            "recordatorios_veterinarios"
    }

    override fun doWork(): Result {

        val consultaId = inputData.getInt(
            KEY_CONSULTA_ID,
            -1
        )

        if (consultaId <= 0) {
            return Result.failure()
        }

        val permisoOtorgado =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        applicationContext,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED

        if (!permisoOtorgado) {
            return Result.success()
        }

        val administrador = applicationContext.getSystemService(
            NotificationManager::class.java
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val canal = NotificationChannel(
                CANAL_ID,
                "Recordatorios veterinarios",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            canal.description =
                "Recordatorios de seguimiento de consultas"

            administrador.createNotificationChannel(canal)
        }

        val notificacion = NotificationCompat.Builder(
            applicationContext,
            CANAL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(
                "Recordatorio de consulta #$consultaId"
            )
            .setContentText(
                "Revisa el seguimiento de esta consulta veterinaria."
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        administrador.notify(
            100000 + consultaId,
            notificacion
        )

        return Result.success()
    }
}
