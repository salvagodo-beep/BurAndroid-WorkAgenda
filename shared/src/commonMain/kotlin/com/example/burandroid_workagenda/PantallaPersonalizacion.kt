package com.example.burandroid_workagenda

import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.ExperimentalResourceApi
import burandroid_workagenda.shared.generated.resources.Res
import burandroid_workagenda.shared.generated.resources.arimo
import burandroid_workagenda.shared.generated.resources.open_sans
import burandroid_workagenda.shared.generated.resources.roboto
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun PantallaPersonalizacion(
    usuario: String,
    passwordActual: String,
    modoOscuro: Boolean,
    colorSeleccionado: String,
    alertasActivas: Boolean,
    sonidoActivo: Boolean,
    escalaTexto: Float,
    tipoLetra: String,
    onEscalaTextoChange: (Float) -> Unit,
    onTipoLetraChange: (String) -> Unit,
    onGuardarPassword: (String) -> Unit,
    onCrearUsuario: (String, String) -> String,
    onModoOscuroChange: (Boolean) -> Unit,
    onColorChange: (String) -> Unit,
    onAlertasChange: (Boolean) -> Unit,
    onSonidoChange: (Boolean) -> Unit,
    onVolver: () -> Unit
) {
    var passwordAnterior by remember { mutableStateOf("") }
    var passwordNueva by remember { mutableStateOf("") }
    var repetirPassword by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    var nuevoUsuario by remember { mutableStateOf("") }
    var passwordNuevoUsuario by remember { mutableStateOf("") }
    var repetirPasswordNuevoUsuario by remember { mutableStateOf("") }
    var mensajeNuevoUsuario by remember { mutableStateOf("") }

    var espaciadoLetras by remember { mutableFloatStateOf(0.07f) }

    var lupaActiva by remember { mutableStateOf(false) }
    var zoomLupa by remember { mutableFloatStateOf(2f) }
    var desplazamientoX by remember { mutableFloatStateOf(0f) }
    var desplazamientoY by remember { mutableFloatStateOf(0f) }

    val familiaFuente = when (tipoLetra) {
        "Arimo" -> FontFamily(Font(Res.font.arimo))
        "Open Sans" -> FontFamily(Font(Res.font.open_sans))
        "Roboto" -> FontFamily(Font(Res.font.roboto))
        else -> FontFamily(Font(Res.font.arimo))
    }

    val tamanoTexto = (18f + ((escalaTexto - 1f) * 6f))
        .coerceIn(18f, 24f)

    val estiloLectura = TextStyle(
        fontFamily = familiaFuente,
        fontStyle = FontStyle.Normal,
        fontSize = tamanoTexto.sp,
        letterSpacing = (tamanoTexto * espaciadoLetras).sp
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
            .clipToBounds()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .graphicsLayer {
                    if (lupaActiva) {
                        scaleX = zoomLupa
                        scaleY = zoomLupa
                        translationX = desplazamientoX
                        translationY = desplazamientoY
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                    } else {
                        scaleX = 1f
                        scaleY = 1f
                        translationX = 0f
                        translationY = 0f
                    }
                }
                .pointerInput(lupaActiva, zoomLupa) {
                    if (lupaActiva) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            desplazamientoX += dragAmount.x
                            desplazamientoY += dragAmount.y
                        }
                    }
                }
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Mi perfil",
                style = MaterialTheme.typography.headlineMedium.merge(estiloLectura)
            )

            Text(
                text = "Usuario: $usuario",
                style = estiloLectura
            )

            HorizontalDivider()

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Cambiar contraseña",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge.merge(estiloLectura)
                )
                AyudaContextual(
                    titulo = "Cambiar contraseña",
                    explicacion = "Puedes actualizar la contraseña de tu cuenta desde este apartado."
                )
            }

            OutlinedTextField(
                value = passwordAnterior,
                onValueChange = { passwordAnterior = it },
                label = { Text("Contraseña actual") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = passwordNueva,
                onValueChange = { passwordNueva = it },
                label = { Text("Nueva contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = repetirPassword,
                onValueChange = { repetirPassword = it },
                label = { Text("Repetir nueva contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    val passwordValida =
                        passwordNueva.length >= 8 &&
                                passwordNueva.any { it.isDigit() } &&
                                passwordNueva.any { !it.isLetterOrDigit() }

                    mensaje = when {
                        passwordAnterior != passwordActual ->
                            "La contraseña actual no es correcta"

                        !passwordValida ->
                            "Debe tener al menos 8 caracteres, un número y un símbolo"

                        passwordNueva != repetirPassword ->
                            "Las contraseñas nuevas no coinciden"

                        else -> {
                            onGuardarPassword(passwordNueva)
                            passwordAnterior = ""
                            passwordNueva = ""
                            repetirPassword = ""
                            "Contraseña modificada correctamente"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar contraseña")
            }

            if (mensaje.isNotBlank()) {
                Text(mensaje, style = estiloLectura)
            }

            HorizontalDivider()

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Crear nuevo usuario",
                    style = MaterialTheme.typography.titleLarge.merge(estiloLectura),
                    modifier = Modifier.weight(1f)
                )
                AyudaContextual(
                    titulo = "Crear otro usuario",
                    explicacion = "Este formulario permite registrar una cuenta adicional sin cerrar la sesión actual."
                )
            }

            Text(
                text = "Puedes registrar otra cuenta sin cerrar tu sesión actual.",
                style = estiloLectura
            )

            OutlinedTextField(
                value = nuevoUsuario,
                onValueChange = { nuevoUsuario = it },
                label = { Text("Nombre del nuevo usuario") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = passwordNuevoUsuario,
                onValueChange = { passwordNuevoUsuario = it },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = repetirPasswordNuevoUsuario,
                onValueChange = { repetirPasswordNuevoUsuario = it },
                label = { Text("Repetir contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    mensajeNuevoUsuario = when {
                        nuevoUsuario.isBlank() ->
                            "Introduce un nombre de usuario"

                        nuevoUsuario.any { it.isWhitespace() } ->
                            "El nombre de usuario no puede contener espacios"

                        passwordNuevoUsuario != repetirPasswordNuevoUsuario ->
                            "Las contraseñas no coinciden"

                        passwordNuevoUsuario.length < 8 ||
                                passwordNuevoUsuario.none { it.isDigit() } ||
                                passwordNuevoUsuario.none { !it.isLetterOrDigit() } ->
                            "La contraseña debe tener 8 caracteres, un número y un símbolo"

                        else -> {
                            onCrearUsuario(
                                nuevoUsuario.trim(),
                                passwordNuevoUsuario
                            ).also { resultado ->
                                if (resultado == "Usuario creado correctamente") {
                                    nuevoUsuario = ""
                                    passwordNuevoUsuario = ""
                                    repetirPasswordNuevoUsuario = ""
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear usuario")
            }

            if (mensajeNuevoUsuario.isNotBlank()) {
                Text(
                    text = mensajeNuevoUsuario,
                    style = estiloLectura
                )
            }

            HorizontalDivider()

            Text(
                text = "Personalización visual",
                style = MaterialTheme.typography.titleLarge.merge(estiloLectura)
            )

            Text("Color de la aplicación", style = estiloLectura)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Turquesa", "Coral", "Azul noche").forEach { color ->
                    if (colorSeleccionado == color) {
                        Button(
                            onClick = { onColorChange(color) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(color)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onColorChange(color) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(color)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Modo oscuro", style = estiloLectura)
                    Text(
                        if (modoOscuro) "Activado" else "Desactivado",
                        style = estiloLectura
                    )
                }

                Switch(
                    checked = modoOscuro,
                    onCheckedChange = onModoOscuroChange
                )
            }

            HorizontalDivider()

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Accesibilidad y lectura",
                    style = MaterialTheme.typography.titleLarge.merge(estiloLectura),
                    modifier = Modifier.weight(1f)
                )
                AyudaContextual(
                    titulo = "Opciones de lectura",
                    explicacion = "Personaliza el tamaño, la tipografía y la separación entre letras para mejorar la comodidad de lectura."
                )
            }

            Text(
                text = "Tamaño de letra: ${tamanoTexto.toInt()} sp",
                style = estiloLectura
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        onEscalaTextoChange(
                            (escalaTexto - 0.1f).coerceAtLeast(1f)
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("A−")
                }

                OutlinedButton(
                    onClick = {
                        onEscalaTextoChange(
                            (escalaTexto + 0.1f).coerceAtMost(2f)
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("A+")
                }

                OutlinedButton(
                    onClick = { onEscalaTextoChange(1f) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Restablecer")
                }
            }

            Text("Tipo de letra", style = estiloLectura)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

                listOf("Arimo", "Open Sans", "Roboto").forEach { tipo ->
                    if (tipoLetra == tipo) {
                        Button(
                            onClick = { onTipoLetraChange(tipo) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tipo)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onTipoLetraChange(tipo) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tipo)
                        }
                    }
                }
            }

            Text(
                text = "Espaciado entre letras: ${(espaciadoLetras * 100).toInt()} %",
                style = estiloLectura
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        espaciadoLetras =
                            (espaciadoLetras - 0.01f).coerceAtLeast(0.07f)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("−")
                }

                OutlinedButton(
                    onClick = {
                        espaciadoLetras =
                            (espaciadoLetras + 0.01f).coerceAtMost(0.14f)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+")
                }

                OutlinedButton(
                    onClick = { espaciadoLetras = 0.07f },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Restablecer")
                }
            }

            HorizontalDivider()

            Text(
                text = "Configuración de alertas",
                style = MaterialTheme.typography.titleLarge.merge(estiloLectura)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Activar alertas", style = estiloLectura)
                    Text("Avisos de próximas citas", style = estiloLectura)
                }

                Switch(
                    checked = alertasActivas,
                    onCheckedChange = onAlertasChange
                )
            }

            Text("Antelación de las alertas: 5 minutos", style = estiloLectura)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Sonido de notificación", style = estiloLectura)
                    Text("Reproducir sonido al avisar", style = estiloLectura)
                }

                Switch(
                    checked = sonidoActivo,
                    onCheckedChange = onSonidoChange
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver a la agenda")
            }
        }

        if (lupaActiva) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            zoomLupa = (zoomLupa - 0.5f).coerceAtLeast(1.5f)
                        }
                    ) {
                        Text("−")
                    }

                    Text(
                        text = "${zoomLupa}x",
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )

                    OutlinedButton(
                        onClick = {
                            zoomLupa = (zoomLupa + 0.5f).coerceAtMost(3f)
                        }
                    ) {
                        Text("+")
                    }
                }

                Button(
                    onClick = {
                        lupaActiva = false
                        desplazamientoX = 0f
                        desplazamientoY = 0f
                    }
                ) {
                    Text("Cerrar lupa")
                }
            }
        } else {
            Button(
                onClick = {
                    lupaActiva = true
                    zoomLupa = 2f
                    desplazamientoX = 0f
                    desplazamientoY = 0f
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Text("🔍 Lupa")
            }
        }
    }
}