
package com.example.burandroid_workagenda

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaChat(
    usuario: String,
    salas: List<SalaChat>,
    onCrearSala: (String) -> Unit,
    onInvitar: (Int, String) -> Unit,
    onAceptarInvitacion: (Int, String) -> Unit,
    onVolver: () -> Unit
) {
    var nombreSala by remember { mutableStateOf("") }
    var nombreInvitado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "Chat de WorkAgenda",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text(
                "Organiza conversaciones por salas.",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium
            )
            AyudaContextual(
                "Ayuda del chat",
                "Crea una sala con un nombre reconocible. Para incorporar a otra persona, escribe su nombre de usuario y pulsa Invitar compañero. La invitación aparecerá como pendiente y podrá aceptarse desde esta pantalla."
            )
        }

        Spacer(Modifier.height(16.dp))

        Text("Crear una sala")

        OutlinedTextField(
            value = nombreSala,
            onValueChange = { nombreSala = it },
            label = { Text("Nombre de la sala") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (nombreSala.isNotBlank()) {
                    onCrearSala(nombreSala.trim())
                    nombreSala = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crear sala")
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Mis salas",
            style = MaterialTheme.typography.titleLarge
        )

        if (salas.isEmpty()) {
            Text("Todavía no hay salas creadas.")
        }

        salas.forEach { sala ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        sala.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("Creador: ${sala.creador}")

                    Text("Participantes: ${sala.participantes.joinToString()}")

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = nombreInvitado,
                        onValueChange = { nombreInvitado = it },
                        label = { Text("Usuario a invitar") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (nombreInvitado.isNotBlank()) {
                                onInvitar(sala.id, nombreInvitado.trim())
                                nombreInvitado = ""
                            }
                        }
                    ) {
                        Text("Invitar compañero")
                    }

                    if (sala.invitaciones.isNotEmpty()) {
                        Text("Invitaciones pendientes:")

                        sala.invitaciones.forEach { invitado ->
                            Text(invitado)

                            Button(
                                onClick = {
                                    onAceptarInvitacion(sala.id, invitado)
                                }
                            ) {
                                Text("Aceptar invitación")
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver a la agenda")
        }
    }
}
