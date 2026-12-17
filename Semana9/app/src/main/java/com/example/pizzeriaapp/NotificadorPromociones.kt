
package com.example.pizzeriaapp

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Notificaciones locales de promociones de la pizzería.
 */
object NotificadorPromociones {

    private const val ID_CANAL = "promociones_pizzeria"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                ID_CANAL,
                "Promociones",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Ofertas y promociones de la pizzería"
            }

            val gestor = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            gestor.createNotificationChannel(canal)
        }
    }

    /**
     * Muestra una notificación local cuando se registra
     * una promoción. Devuelve false si falta el permiso.
     */
    fun notificarPromocion(
        context: Context,
        promocionId: Int,
        titulo: String,
        descripcion: String
    ): Boolean {

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        crearCanal(context)

        val intent = Intent(
            context,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val idNotificacion = 100_000 + promocionId

        val abrirApp = PendingIntent.getActivity(
            context,
            idNotificacion,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {
            Notification.Builder(context, ID_CANAL)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }

        val notificacion = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🍕 $titulo")
            .setContentText(descripcion)
            .setStyle(
                Notification.BigTextStyle()
                    .bigText(descripcion)
            )
            .setAutoCancel(true)
            .setContentIntent(abrirApp)
            .build()

        val gestor = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        gestor.notify(idNotificacion, notificacion)

        return true
    }
}
