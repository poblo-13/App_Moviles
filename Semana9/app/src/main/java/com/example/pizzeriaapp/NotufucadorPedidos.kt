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
import com.example.pizzeriaapp.model.pizzeria.EstadoPedido

/**
 * Notificaciones locales de los cambios de estado de pedidos.
 * El permiso POST_NOTIFICATIONS debe solicitarse en la interfaz para Android 13+.
 */
object NotificadorPedidos {

    private const val ID_CANAL = "estados_pedidos"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                ID_CANAL,
                "Estado de pedidos",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Avisos cuando un pedido sale a reparto o se entrega"
            }
            val gestor = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager
            gestor.createNotificationChannel(canal)
        }
    }

    /** Devuelve false si falta el permiso para mostrar la notificación. */
    fun notificarCambio(
        context: Context,
        pedidoId: Int,
        tipoPizza: String,
        nuevoEstado: EstadoPedido
    ): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        crearCanal(context)

        val texto = when (nuevoEstado) {
            EstadoPedido.EN_PREPARACION -> "Tu pedido está en preparación."
            EstadoPedido.EN_CAMINO -> "¡Tu pizza $tipoPizza va en camino!"
            EstadoPedido.ENTREGADO -> "Tu pedido de $tipoPizza fue entregado."
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val abrirApp = PendingIntent.getActivity(
            context,
            pedidoId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, ID_CANAL)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }

        val notificacion = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Pedido #$pedidoId · ${nuevoEstado.descripcion}")
            .setContentText(texto)
            .setAutoCancel(true)
            .setContentIntent(abrirApp)
            .build()

        val gestor = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager
        gestor.notify(pedidoId, notificacion)
        return true
    }
}
