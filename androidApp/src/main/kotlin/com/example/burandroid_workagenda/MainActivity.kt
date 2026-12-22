
package com.example.burandroid_workagenda

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private val solicitarPermisoNotificaciones =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // El usuario ha respondido al permiso.
        }

    private val solicitarPermisoMicrofono =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // El usuario ha respondido al permiso del micrófono.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        crearCanalNotificaciones()
        comprobarPermisoNotificaciones()
        comprobarPermisoMicrofono()

        val almacenamiento = AlmacenamientoChat(
            crearDataStoreAndroid(applicationContext)
        )

        val grabadorNotasVoz = GrabadorNotasVozAndroid(this)

        setContent {
            App(
                almacenamiento = almacenamiento,
                grabadorNotasVoz = grabadorNotasVoz
            )
        }
    }

    private fun comprobarPermisoMicrofono() {
        val permiso = Manifest.permission.RECORD_AUDIO

        if (
            ContextCompat.checkSelfPermission(
                this,
                permiso
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            solicitarPermisoMicrofono.launch(permiso)
        }
    }

    private fun crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val canal = NotificationChannel(
                "workagenda_citas",
                "Avisos de citas",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos de próximas citas de WorkAgenda"
            }

            val gestor = getSystemService(
                NotificationManager::class.java
            )

            gestor.createNotificationChannel(canal)
        }
    }

    private fun comprobarPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= 33) {

            val permiso = Manifest.permission.POST_NOTIFICATIONS

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    permiso
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                solicitarPermisoNotificaciones.launch(permiso)
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
