package com.example.burandroid_workagenda

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AyudaContextual(
    titulo: String,
    explicacion: String,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    TextButton(
        onClick = { visible = true },
        modifier = modifier.semantics {
            contentDescription = "Información de ayuda: $titulo"
        }
    ) {
        Text(
            text = "ⓘ",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = " Ayuda",
            style = MaterialTheme.typography.labelLarge
        )
    }

    if (visible) {
        AlertDialog(
            onDismissRequest = { visible = false },
            title = {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = explicacion,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { visible = false }
                ) {
                    Text("Entendido")
                }
            }
        )
    }
}

@Composable
fun EtiquetaConAyuda(
    texto: String,
    tituloAyuda: String,
    explicacion: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = texto,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium
        )

        AyudaContextual(
            titulo = tituloAyuda,
            explicacion = explicacion
        )
    }
}