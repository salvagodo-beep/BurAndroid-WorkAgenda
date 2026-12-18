package com.example.burandroid_workagenda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaCitas(
    citaEditar: Cita?,
    onGuardar: (Cita) -> Unit,
    onCancelar: () -> Unit
) {

    var titulo by remember(citaEditar) {
        mutableStateOf(citaEditar?.titulo ?: "")
    }

    var descripcion by remember(citaEditar) {
        mutableStateOf(citaEditar?.descripcion ?: "")
    }

    var fecha by remember(citaEditar) {
        mutableStateOf(citaEditar?.fecha ?: "")
    }

    var horaInicio by remember(citaEditar) {
        mutableStateOf(citaEditar?.horaInicio ?: "")
    }

    var horaFin by remember(citaEditar) {
        mutableStateOf(citaEditar?.horaFin ?: "")
    }

    var mensaje by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text(
                text = if (citaEditar == null) "Nueva cita" else "Modificar cita",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            AyudaContextual(
                "Crear o modificar una cita",
                "Completa el título y la descripción. Introduce la fecha con formato AAAA-MM-DD y las horas con formato HH:MM (24 horas). La hora de finalización debe ser posterior a la de inicio. Pulsa Guardar para conservar la cita."
            )
        }

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título de la cita") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = fecha,
            onValueChange = { fecha = it },
            label = { Text("Fecha (AAAA-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = horaInicio,
            onValueChange = { horaInicio = it },
            label = { Text("Hora de inicio (HH:MM)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = horaFin,
            onValueChange = { horaFin = it },
            label = { Text("Hora de finalización (HH:MM)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (mensaje.isNotEmpty()) {
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Button(
                onClick = {

                    val fechaValida = Regex(
                        "^\\d{4}-\\d{2}-\\d{2}$"
                    ).matches(fecha)

                    val horaValida = Regex(
                        "^([01]\\d|2[0-3]):[0-5]\\d$"
                    )

                    when {
                        titulo.isBlank() -> {
                            mensaje = "Introduce el título de la cita"
                        }

                        !fechaValida -> {
                            mensaje = "Introduce la fecha con formato AAAA-MM-DD"
                        }

                        !horaValida.matches(horaInicio) ||
                                !horaValida.matches(horaFin) -> {
                            mensaje = "Introduce las horas con formato HH:MM"
                        }

                        horaFin <= horaInicio -> {
                            mensaje = "La hora final debe ser posterior a la inicial"
                        }

                        else -> {
                            onGuardar(
                                Cita(
                                    id = citaEditar?.id ?: 0,
                                    titulo = titulo.trim(),
                                    descripcion = descripcion.trim(),
                                    fecha = fecha,
                                    horaInicio = horaInicio,
                                    horaFin = horaFin
                                )
                            )
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Guardar")
            }

            OutlinedButton(
                onClick = onCancelar,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancelar")
            }
        }
    }
}
