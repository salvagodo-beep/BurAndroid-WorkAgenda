
package com.example.burandroid_workagenda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaChat(
    usuario: String,
    salas: List<SalaChat>,
    mensajes: List<MensajeChat>,
    notasVoz: List<NotaVoz>,
    grabandoNotaVoz: Boolean,
    errorNotaVoz: String,
    onCrearSala: (String) -> Unit,
    onInvitar: (Int, String) -> Unit,
    onAceptarInvitacion: (Int, String) -> Unit,
    onEnviarMensaje: (Int, String) -> Unit,
    onIniciarGrabacion: (Int) -> Unit,
    onDetenerGrabacion: () -> Unit,
    onReproducirNota: (NotaVoz) -> Unit,
    onDetenerReproduccion: () -> Unit,
    onVolver: () -> Unit
) {
    var nombreSala by remember { mutableStateOf("") }
    var nombreInvitado by remember { mutableStateOf("") }
    var textoMensaje by remember { mutableStateOf("") }
    var salaSeleccionadaId by remember { mutableStateOf<Int?>(null) }

    val salaSeleccionada = salas.firstOrNull {
        it.id == salaSeleccionadaId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Chat de WorkAgenda",
            style = MaterialTheme.typography.headlineSmall
        )

        Text("Organiza conversaciones por salas.")

        AyudaContextual(
            titulo = "Ayuda del chat",
            explicacion = "Crea una sala para organizar una conversación. " +
                    "Puedes invitar a otros usuarios y enviar mensajes dentro " +
                    "de la sala seleccionada. También puedes grabar y reproducir notas de voz."
        )

        OutlinedTextField(
            value = nombreSala,
            onValueChange = { nombreSala = it },
            label = { Text("Nombre de la nueva sala") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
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

        Text(
            text = "Mis salas",
            style = MaterialTheme.typography.titleMedium
        )

        if (salas.isEmpty()) {
            Text("Todavía no hay salas creadas.")
        }

        salas.forEach { sala ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = sala.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("Creada por: ${sala.creador}")
                    Text("Participantes: ${sala.participantes.joinToString()}")

                    Button(
                        onClick = {
                            salaSeleccionadaId = sala.id
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (salaSeleccionadaId == sala.id) {
                                "Sala seleccionada"
                            } else {
                                "Abrir conversación"
                            }
                        )
                    }

                    OutlinedTextField(
                        value = nombreInvitado,
                        onValueChange = { nombreInvitado = it },
                        label = { Text("Usuario al que invitar") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedButton(
                        onClick = {
                            if (nombreInvitado.isNotBlank()) {
                                onInvitar(sala.id, nombreInvitado.trim())
                                nombreInvitado = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Invitar usuario")
                    }

                    sala.invitaciones.forEach { invitado ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Invitación: $invitado")

                            if (invitado == usuario) {
                                OutlinedButton(
                                    onClick = {
                                        onAceptarInvitacion(sala.id, usuario)
                                    }
                                ) {
                                    Text("Aceptar")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (salaSeleccionada != null) {
            Spacer(Modifier.height(8.dp))

            Text(
                text = "Conversación: ${salaSeleccionada.nombre}",
                style = MaterialTheme.typography.titleLarge
            )

            // Mensajes de texto
            val mensajesSala = mensajes.filter {
                it.salaId == salaSeleccionada.id
            }

            if (mensajesSala.isEmpty()) {
                Text("Todavía no hay mensajes en esta sala.")
            } else {
                mensajesSala.forEach { mensaje ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = mensaje.autor,
                                style = MaterialTheme.typography.labelLarge
                            )

                            Text(mensaje.texto)
                        }
                    }
                }
            }

            // Notas de voz
            val notasSala = notasVoz.filter {
                it.salaId == salaSeleccionada.id
            }

            if (notasSala.isNotEmpty()) {
                Text(
                    "Notas de voz",
                    style = MaterialTheme.typography.titleMedium
                )

                notasSala.forEach { nota ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Nota de voz de ${nota.autor}",
                                style = MaterialTheme.typography.labelLarge
                            )

                            Text("Duración: ${nota.duracionSegundos} segundos")

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onReproducirNota(nota)
                                    }
                                ) {
                                    Text("▶ Reproducir")
                                }

                                OutlinedButton(
                                    onClick = onDetenerReproduccion
                                ) {
                                    Text("Detener")
                                }
                            }
                        }
                    }
                }
            }

            // Controles de grabación
            if (grabandoNotaVoz) {
                Text(
                    "● Grabando nota de voz...",
                    color = MaterialTheme.colorScheme.error
                )

                Button(
                    onClick = onDetenerGrabacion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Detener y guardar grabación")
                }
            } else {
                OutlinedButton(
                    onClick = {
                        onIniciarGrabacion(salaSeleccionada.id)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🎙 Grabar nota de voz")
                }
            }

            if (errorNotaVoz.isNotBlank()) {
                Text(
                    text = errorNotaVoz,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Envío de mensajes de texto
            OutlinedTextField(
                value = textoMensaje,
                onValueChange = { textoMensaje = it },
                label = { Text("Escribe un mensaje") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (textoMensaje.isNotBlank()) {
                        onEnviarMensaje(
                            salaSeleccionada.id,
                            textoMensaje.trim()
                        )
                        textoMensaje = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar mensaje")
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver a la agenda")
        }
    }
}
