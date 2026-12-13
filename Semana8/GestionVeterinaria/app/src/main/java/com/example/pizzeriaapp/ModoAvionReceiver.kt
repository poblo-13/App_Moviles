
package com.example.pizzeriaapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ModoAvionReceiver(
    private val onCambio: (Boolean) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        if (intent.action != Intent.ACTION_AIRPLANE_MODE_CHANGED) {
            return
        }

        val activado = intent.getBooleanExtra("state", false)

        onCambio(activado)
    }
}
