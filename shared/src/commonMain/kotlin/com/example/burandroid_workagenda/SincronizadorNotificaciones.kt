
package com.example.burandroid_workagenda

import androidx.compose.runtime.Composable

@Composable
expect fun SincronizarNotificaciones(
    citas: List<Cita>,
    alertasActivas: Boolean
)
