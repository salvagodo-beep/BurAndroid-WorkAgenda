
package com.example.burandroid_workagenda

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun SincronizarNotificaciones(
    citas: List<Cita>,
    alertasActivas: Boolean
) {
    val context = LocalContext.current
    val citasActuales = citas.toList()

    LaunchedEffect(citasActuales, alertasActivas) {
        if (alertasActivas) {
            citasActuales.forEach { cita ->
                programarNotificacion(context, cita)
            }
        } else {
            citasActuales.forEach { cita ->
                cancelarNotificacion(context, cita.id)
            }
        }
    }
}

