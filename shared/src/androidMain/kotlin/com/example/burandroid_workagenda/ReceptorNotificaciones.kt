
package com.example.burandroid_workagenda

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class ReceptorNotificaciones : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val gestor = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        // Crear el canal de notificaciones para Android 8 o superior.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                "workagenda_citas",
                "Avisos de WorkAgenda",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos de próximas citas"
            }

            gestor.createNotificationChannel(canal)
        }

        val titulo = intent.getStringExtra("titulo")
            ?: "Próxima cita"

        val descripcion = intent.getStringExtra("descripcion")
            ?: "Tu cita comienza en cinco minutos."

        val notificacion = NotificationCompat.Builder(
            context,
            "workagenda_citas"
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(descripcion)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(descripcion)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        gestor.notify(
            intent.getIntExtra("idCita", 1),
            notificacion
        )
    }
}
