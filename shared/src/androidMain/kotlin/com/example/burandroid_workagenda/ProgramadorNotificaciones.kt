
package com.example.burandroid_workagenda

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDateTime
import java.time.ZoneId

fun programarNotificacion(
    context: Context,
    cita: Cita
) {
    try {
        // Primero cancelamos cualquier alarma anterior de esta cita.
        cancelarNotificacion(context, cita.id)

        val fechaHora = LocalDateTime.parse(
            "${cita.fecha}T${cita.horaInicio}"
        )

        val instanteAlerta = fechaHora
            .minusMinutes(5)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        // No programamos avisos cuyo momento ya ha pasado.
        if (instanteAlerta <= System.currentTimeMillis()) {
            return
        }

        val intent = Intent(
            context,
            ReceptorNotificaciones::class.java
        ).apply {
            putExtra("idCita", cita.id)
            putExtra("titulo", "Próxima cita: ${cita.titulo}")
            putExtra(
                "descripcion",
                "Tu cita comienza a las ${cita.horaInicio}."
            )
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            cita.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                instanteAlerta,
                pendingIntent
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                instanteAlerta,
                pendingIntent
            )
        }

    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun cancelarNotificacion(
    context: Context,
    idCita: Int
) {
    val intent = Intent(
        context,
        ReceptorNotificaciones::class.java
    )

    val pendingIntent = PendingIntent.getBroadcast(
        context,
        idCita,
        intent,
        PendingIntent.FLAG_NO_CREATE or
                PendingIntent.FLAG_IMMUTABLE
    )

    if (pendingIntent != null) {
        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}
