package com.example.burandroid_workagenda

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun LupaDinamica(
    modifier: Modifier = Modifier,
    contenido: @Composable BoxScope.() -> Unit
) {
    var activa by remember { mutableStateOf(false) }
    var aumento by remember { mutableFloatStateOf(2f) }
    var posicion by remember { mutableStateOf(Offset.Zero) }
    var hayPosicion by remember { mutableStateOf(false) }

    val capa = rememberGraphicsLayer()

    // Obtenemos el color fuera del bloque de dibujo.
    val colorBorde = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(activa) {
                if (activa) {
                    awaitPointerEventScope {
                        while (true) {
                            val evento = awaitPointerEvent(
                                pass = PointerEventPass.Initial
                            )

                            val cambio = evento.changes.firstOrNull()

                            if (cambio != null) {
                                posicion = cambio.position
                                hayPosicion = true
                            }
                        }
                    }
                }
            }
            .drawWithContent {
                // Registramos el contenido original.
                capa.record {
                    this@drawWithContent.drawContent()
                }

                // Dibujamos la interfaz a tamaño normal.
                drawLayer(capa)

                // Dibujamos la ampliación dentro del círculo.
                if (activa && hayPosicion) {

                    val radio = 95.dp.toPx()
                    val centro = posicion

                    val circulo = Path().apply {
                        addOval(
                            Rect(
                                left = centro.x - radio,
                                top = centro.y - radio,
                                right = centro.x + radio,
                                bottom = centro.y + radio
                            )
                        )
                    }

                    clipPath(circulo) {
                        withTransform({
                            translate(
                                left = centro.x - centro.x * aumento,
                                top = centro.y - centro.y * aumento
                            )

                            scale(
                                scaleX = aumento,
                                scaleY = aumento,
                                pivot = Offset.Zero
                            )
                        }) {
                            drawLayer(capa)
                        }
                    }

                    // Borde circular de la lupa.
                    drawCircle(
                        color = colorBorde,
                        radius = radio,
                        center = centro,
                        style = Stroke(
                            width = 4.dp.toPx()
                        )
                    )
                }
            }
    ) {

        contenido(this)

        if (activa) {
            Button(
                onClick = {
                    aumento = when {
                        aumento < 2.5f -> 2.5f
                        aumento < 3f -> 3f
                        else -> 2f
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text("${aumento}x")
            }
        }

        Button(
            onClick = {
                activa = !activa
                hayPosicion = false
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text(
                if (activa) "Cerrar lupa" else "🔍 Lupa"
            )
        }
    }
}