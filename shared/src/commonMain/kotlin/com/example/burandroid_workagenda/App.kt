package com.example.burandroid_workagenda

import org.jetbrains.compose.resources.Font
import burandroid_workagenda.shared.generated.resources.arimo
import burandroid_workagenda.shared.generated.resources.open_sans
import burandroid_workagenda.shared.generated.resources.roboto
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.delay
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import burandroid_workagenda.shared.generated.resources.BurAndroid_logo
import burandroid_workagenda.shared.generated.resources.Res
import org.jetbrains.compose.resources.painterResource
import kotlinx.coroutines.launch




private val nombresMeses = listOf(
    "Enero", "Febrero", "Marzo", "Abril",
    "Mayo", "Junio", "Julio", "Agosto",
    "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

private val nombresDias = listOf(
    "Lunes", "Martes", "Miércoles", "Jueves",
    "Viernes", "Sábado", "Domingo"
)

@Composable
fun App(
    almacenamiento: AlmacenamientoChat? = null,
    grabadorNotasVoz: GrabadorNotasVoz? = null
) {
    val scope = rememberCoroutineScope()

    var grabandoNotaVoz by remember { mutableStateOf(false) }
    var errorNotaVoz by remember { mutableStateOf("") }

    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    // Usuarios registrados durante la ejecución de la aplicación.
    val usuarios = remember { mutableStateListOf<UsuarioAgenda>() }

    var accesoConcedido by remember { mutableStateOf(false) }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var mostrarConfiguracion by remember { mutableStateOf(false) }

    var citaEditar by remember { mutableStateOf<Cita?>(null) }

    val citas = remember { mutableStateListOf<Cita>() }


    val salas = remember { mutableStateListOf<SalaChat>() }
    val mensajes = remember { mutableStateListOf<MensajeChat>() }
    val notasVoz = remember { mutableStateListOf<NotaVoz>() }
    var mostrarChat by remember { mutableStateOf(false) }
    var mostrarAyuda by remember { mutableStateOf(false) }

// Recuperar las notas de voz guardadas al iniciar la aplicación.
    LaunchedEffect(grabadorNotasVoz) {
        if (grabadorNotasVoz != null) {
            try {
                val notasGuardadas = grabadorNotasVoz.obtenerNotas()

                notasVoz.clear()
                notasVoz.addAll(notasGuardadas)
            } catch (e: Exception) {
                errorNotaVoz = "No se pudieron recuperar las notas de voz."
            }
        }
    }


    var siguienteId by remember { mutableStateOf(1) }

    // Preferencias del usuario

    var modoOscuro by remember { mutableStateOf(false) }
    var colorSeleccionado by remember { mutableStateOf("Turquesa") }
    var alertasActivas by remember { mutableStateOf(true) }
    var sonidoActivo by remember { mutableStateOf(true) }
    var escalaTexto by remember { mutableStateOf(1.0f) }
    var tipoLetra by remember { mutableStateOf("Arimo") }
    // Lupa temporal: amplía la tipografía de la pantalla sin modificar la preferencia A+/A−.
    var lupaActiva by remember { mutableStateOf(false) }
    var aumentoLupa by remember { mutableStateOf(1.5f) }
    // Control de las alertas de las citas
    var citaAviso by remember { mutableStateOf<Cita?>(null) }
    val idsAvisados = remember { mutableStateListOf<Int>() }

    // Comprobar las citas cada 10 segundos
    LaunchedEffect(accesoConcedido, alertasActivas) {
        while (true) {

            if (accesoConcedido && alertasActivas) {

                val citasPendientes = obtenerCitasParaAvisar(
                    citas = citas,
                    idsAvisados = idsAvisados.toSet()
                )

                val siguienteAviso = citasPendientes.firstOrNull()

                if (siguienteAviso != null) {
                    citaAviso = siguienteAviso
                    idsAvisados.add(siguienteAviso.id)
                }
            }

            delay(10_000)
        }
    }


    // Reproducir sonido cuando aparece una alerta
    LaunchedEffect(citaAviso?.id) {
        if (citaAviso != null && sonidoActivo) {
            reproducirSonidoAlerta()
        }
    }


    val colorPrincipal = when (colorSeleccionado) {
        "Coral" -> Color(0xFFFF6B6B)
        "Azul noche" -> Color(0xFF243B53)
        else -> Color(0xFF00A6A6)
    }

    val esquemaClaro = lightColorScheme(
        primary = colorPrincipal,
        secondary = colorPrincipal,
        background = Color(0xFFF0F4F5),
        surface = Color(0xFFF0F4F5)
    )

    val esquemaOscuro = darkColorScheme(
        primary = colorPrincipal,
        secondary = colorPrincipal
    )

    // ======================================================
// CONFIGURACIÓN DE TIPOGRAFÍA Y ACCESIBILIDAD
// ======================================================

    val tipografiaBase = Typography()

// Selección de la fuente tipográfica
    val familiaFuente = when (tipoLetra) {

        "Arimo" -> FontFamily(
            Font(Res.font.arimo)
        )

        "Open Sans" -> FontFamily(
            Font(Res.font.open_sans)
        )

        "Roboto" -> FontFamily(
            Font(Res.font.roboto)
        )

        else -> FontFamily(
            Font(Res.font.arimo)
        )
    }

    // Aplicar el tamaño de letra y la familia seleccionada.
// La lupa dinámica no modifica el tamaño global.
    fun escalar(
        estilo: androidx.compose.ui.text.TextStyle
    ): androidx.compose.ui.text.TextStyle {

        return estilo.copy(
            fontSize = estilo.fontSize * escalaTexto,
            fontFamily = familiaFuente
        )
    }

// Tipografía accesible aplicada globalmente
    val tipografiaAccesible = Typography(

        displayLarge = escalar(tipografiaBase.displayLarge),
        displayMedium = escalar(tipografiaBase.displayMedium),
        displaySmall = escalar(tipografiaBase.displaySmall),

        headlineLarge = escalar(tipografiaBase.headlineLarge),
        headlineMedium = escalar(tipografiaBase.headlineMedium),
        headlineSmall = escalar(tipografiaBase.headlineSmall),

        titleLarge = escalar(tipografiaBase.titleLarge),
        titleMedium = escalar(tipografiaBase.titleMedium),
        titleSmall = escalar(tipografiaBase.titleSmall),

        bodyLarge = escalar(tipografiaBase.bodyLarge),
        bodyMedium = escalar(tipografiaBase.bodyMedium),
        bodySmall = escalar(tipografiaBase.bodySmall),

        labelLarge = escalar(tipografiaBase.labelLarge),
        labelMedium = escalar(tipografiaBase.labelMedium),
        labelSmall = escalar(tipografiaBase.labelSmall)
    )


    MaterialTheme(
        colorScheme = if (modoOscuro) esquemaOscuro else esquemaClaro,
        typography = tipografiaAccesible
    ) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            LupaDinamica(
                modifier = Modifier.fillMaxSize()
            ){

            // Sincronizar las citas con las notificaciones de Android
            SincronizarNotificaciones(
                citas = citas,
                alertasActivas = alertasActivas
            )

            when {

                !accesoConcedido -> {

                    PantallaLogin(
                        usuario = usuario,
                        password = password,
                        mensaje = mensaje,
                        onUsuarioChange = { usuario = it },
                        onPasswordChange = { password = it },
                        onAcceder = {

                            val passwordValida =
                                password.length >= 8 &&
                                        password.any { it.isDigit() } &&
                                        password.any { !it.isLetterOrDigit() }

                            when {
                                usuario.isBlank() ->
                                    mensaje = "Introduce tu usuario"

                                !passwordValida ->
                                    mensaje =
                                        "La contraseña debe tener 8 caracteres, un número y un símbolo"

                                usuarios.isEmpty() -> {
                                    usuarios.add(UsuarioAgenda(usuario.trim(), password))
                                    mensaje = ""
                                    accesoConcedido = true
                                }

                                else -> {
                                    val usuarioRegistrado = usuarios.firstOrNull {
                                        it.nombre.equals(usuario.trim(), ignoreCase = true)
                                    }

                                    if (usuarioRegistrado == null) {
                                        mensaje = "El usuario no está registrado"
                                    } else if (usuarioRegistrado.password != password) {
                                        mensaje = "La contraseña no es correcta"
                                    } else {
                                        usuario = usuarioRegistrado.nombre
                                        mensaje = ""
                                        accesoConcedido = true
                                    }
                                }
                            }
                        }
                    )
                }

                mostrarFormulario -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeContentPadding()
                            .verticalScroll(rememberScrollState())
                    ) {

                        PantallaCitas(
                            citaEditar = citaEditar,
                            onGuardar = { cita ->

                                if (citaEditar == null) {
                                    citas.add(cita.copy(id = siguienteId))
                                    siguienteId++
                                } else {
                                    val posicion = citas.indexOfFirst {
                                        it.id == citaEditar!!.id
                                    }

                                    if (posicion != -1) {
                                        citas[posicion] =
                                            cita.copy(id = citaEditar!!.id)
                                    }
                                }

                                citaEditar = null
                                mostrarFormulario = false
                            },
                            onCancelar = {
                                citaEditar = null
                                mostrarFormulario = false
                            }
                        )
                    }
                }

                mostrarConfiguracion -> {

                    PantallaPersonalizacion(
                        usuario = usuario,
                        passwordActual = password,
                        modoOscuro = modoOscuro,
                        colorSeleccionado = colorSeleccionado,
                        alertasActivas = alertasActivas,
                        sonidoActivo = sonidoActivo,
                        escalaTexto = escalaTexto,
                        tipoLetra = tipoLetra,
                        onEscalaTextoChange = { escalaTexto = it },
                        onTipoLetraChange = { tipoLetra = it },

                        onGuardarPassword = { nuevaPassword ->
                            password = nuevaPassword
                            val posicion = usuarios.indexOfFirst {
                                it.nombre.equals(usuario, ignoreCase = true)
                            }
                            if (posicion != -1) {
                                usuarios[posicion] = usuarios[posicion].copy(password = nuevaPassword)
                            }
                        },

                        onCrearUsuario = { nuevoUsuario, nuevaPassword ->
                            when {
                                nuevoUsuario.isBlank() -> "Introduce un nombre de usuario"
                                nuevoUsuario.any { it.isWhitespace() } -> "El usuario no puede contener espacios"
                                usuarios.any { it.nombre.equals(nuevoUsuario.trim(), ignoreCase = true) } ->
                                    "Ese nombre de usuario ya existe"
                                nuevaPassword.length < 8 ||
                                        nuevaPassword.none { it.isDigit() } ||
                                        nuevaPassword.none { !it.isLetterOrDigit() } ->
                                    "La contraseña debe tener 8 caracteres, un número y un símbolo"
                                else -> {
                                    usuarios.add(UsuarioAgenda(nuevoUsuario.trim(), nuevaPassword))
                                    "Usuario creado correctamente"
                                }
                            }
                        },

                        onModoOscuroChange = {
                            modoOscuro = it
                        },

                        onColorChange = {
                            colorSeleccionado = it
                        },

                        onAlertasChange = {
                            alertasActivas = it
                        },

                        onSonidoChange = {
                            sonidoActivo = it
                        },

                        onVolver = {
                            mostrarConfiguracion = false
                        }
                    )
                }

                mostrarChat -> {
                    PantallaChat(
                        usuario = usuario,
                        salas = salas,
                        mensajes = mensajes,

                        notasVoz = notasVoz,
                        grabandoNotaVoz = grabandoNotaVoz,
                        errorNotaVoz = errorNotaVoz,

                        onIniciarGrabacion = { idSala ->
                            if (grabadorNotasVoz == null) {
                                errorNotaVoz = "Grabación de voz no disponible."
                            } else {
                                scope.launch {
                                    try {
                                        errorNotaVoz = ""
                                        val iniciada = grabadorNotasVoz.iniciarGrabacion(
                                            salaId = idSala,
                                            autor = usuario
                                        )
                                        grabandoNotaVoz = iniciada

                                        if (!iniciada) {
                                            errorNotaVoz = "No se pudo iniciar la grabación."
                                        }
                                    } catch (e: Exception) {
                                        grabandoNotaVoz = false
                                        errorNotaVoz = e.message ?: "No se pudo acceder al micrófono."
                                    }
                                }
                            }
                        },

                        onDetenerGrabacion = {
                            scope.launch {
                                try {
                                    val nota = grabadorNotasVoz?.detenerGrabacion()

                                    if (nota != null) {
                                        notasVoz.add(nota)
                                        errorNotaVoz = ""
                                    } else {
                                        errorNotaVoz = "No se pudo guardar la nota de voz."
                                    }
                                } catch (e: Exception) {
                                    errorNotaVoz = e.message ?: "Error al guardar el audio."
                                } finally {
                                    grabandoNotaVoz = false
                                }
                            }
                        },

                        onReproducirNota = { nota ->
                            grabadorNotasVoz?.reproducir(nota)
                        },

                        onDetenerReproduccion = {
                            grabadorNotasVoz?.detenerReproduccion()
                        },

                        onCrearSala = { nombre ->
                            salas.add(
                                SalaChat(
                                    id = (salas.maxOfOrNull { it.id } ?: 0) + 1,
                                    nombre = nombre,
                                    creador = usuario,
                                    participantes = listOf(usuario)
                                )
                            )
                        },

                        onInvitar = { idSala, invitado ->
                            val posicion = salas.indexOfFirst { it.id == idSala }

                            if (posicion != -1) {
                                val sala = salas[posicion]

                                if (
                                    invitado != usuario &&
                                    invitado !in sala.participantes &&
                                    invitado !in sala.invitaciones
                                ) {
                                    salas[posicion] = sala.copy(
                                        invitaciones = sala.invitaciones + invitado
                                    )
                                }
                            }
                        },

                        onAceptarInvitacion = { idSala, invitado ->
                            val posicion = salas.indexOfFirst { it.id == idSala }

                            if (posicion != -1) {
                                val sala = salas[posicion]

                                salas[posicion] = sala.copy(
                                    participantes = sala.participantes + invitado,
                                    invitaciones = sala.invitaciones - invitado
                                )
                            }
                        },

                        onEnviarMensaje = { idSala, texto ->
                            mensajes.add(
                                MensajeChat(
                                    id = (mensajes.maxOfOrNull { it.id } ?: 0) + 1,
                                    salaId = idSala,
                                    autor = usuario,
                                    texto = texto
                                )
                            )
                        },

                        onVolver = {
                            mostrarChat = false
                        }
                    )
                }


                else -> {
                    AgendaPrincipal(
                        usuario = usuario,
                        citas = citas,
                        onChat = {
                            mostrarChat = true
                        },

                        onNuevaCita = {
                            citaEditar = null
                            mostrarFormulario = true
                        },

                        onModificarCita = { cita ->
                            citaEditar = cita
                            mostrarFormulario = true
                        },

                        onConfiguracion = {
                            mostrarConfiguracion = true
                        },

                        onAyuda = { mostrarAyuda = true },
                        lupaActiva = lupaActiva,
                        aumentoLupa = aumentoLupa,
                        onAlternarLupa = { lupaActiva = !lupaActiva },
                        onAumentoLupaChange = { aumentoLupa = it.coerceIn(1.2f, 2.5f) },
                        onCerrarSesion = {
                            password = ""
                            mensaje = ""
                            accesoConcedido = false
                        }
                    )
                }
            }

            if (mostrarAyuda) {
                AlertDialog(
                    onDismissRequest = { mostrarAyuda = false },
                    title = { Text("Ayuda de WorkAgenda") },
                    text = { Text("Usa Mes, Semana o Día para cambiar la vista. Pulsa + Nueva cita para añadir una cita. En Configuración puedes cambiar el aspecto, activar el modo oscuro y ajustar el tamaño y tipo de letra. En Chat puedes crear salas e invitar a otros usuarios.") },
                    confirmButton = { TextButton(onClick = { mostrarAyuda = false }) { Text("Entendido") } }
                )
            }

            // Ventana de aviso de próxima cita
            citaAviso?.let { cita ->

                AlertDialog(
                    onDismissRequest = {
                        citaAviso = null
                    },
                    title = {
                        Text("Próxima cita")
                    },
                    text = {
                        Column {
                            Text(
                                cita.titulo,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.height(8.dp))

                            Text("Fecha: ${cita.fecha}")
                            Text("Hora: ${cita.horaInicio}")

                            if (cita.descripcion.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(cita.descripcion)
                            }

                            Spacer(Modifier.height(8.dp))
                            Text("Tu cita comienza en cinco minutos.")
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                citaAviso = null
                            }
                        ) {
                            Text("Aceptar")
                        }
                    }
                )
            }
        }
    }
}}


private data class UsuarioAgenda(
    val nombre: String,
    val password: String
)

@Composable
fun PantallaLogin(
    usuario: String,
    password: String,
    mensaje: String,
    onUsuarioChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onAcceder: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F4F5))
            .safeContentPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(Res.drawable.BurAndroid_logo),
                contentDescription = "Logotipo BURANDROID SYSTEMS",
                modifier = Modifier
                    .width(230.dp)
                    .height(150.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(Modifier.height(16.dp))

            Text(
                "BURANDROID SYSTEMS",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "WorkAgenda",
                style = MaterialTheme.typography.headlineLarge
            )

            Text("Gestión de agenda corporativa")

            Spacer(Modifier.height(32.dp))

            Text(
                "Bienvenido",
                style = MaterialTheme.typography.headlineSmall
            )

            Text("Accede a tu cuenta corporativa")

            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = usuario,
                onValueChange = onUsuarioChange,
                label = { Text("Usuario") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onAcceder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("INICIAR SESIÓN")
            }

            Spacer(Modifier.height(16.dp))

            Text(mensaje)
        }
    }
}

@Composable
fun AgendaPrincipal(
    usuario: String,
    citas: List<Cita>,
    onNuevaCita: () -> Unit,
    onModificarCita: (Cita) -> Unit,
    onConfiguracion: () -> Unit,
    onChat: () -> Unit,
    onAyuda: () -> Unit,
    lupaActiva: Boolean,
    aumentoLupa: Float,
    onAlternarLupa: () -> Unit,
    onAumentoLupaChange: (Float) -> Unit,
    onCerrarSesion: () -> Unit
) {

    var vistaSeleccionada by remember { mutableStateOf("Mes") }

    var anio by remember { mutableStateOf(2026) }
    var mes by remember { mutableStateOf(12) }
    var diaSeleccionado by remember { mutableStateOf(6) }

    val fechaSeleccionada = crearFecha(anio, mes, diaSeleccionado)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F4F5))
            .safeContentPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 2.dp)
    ) {
        Text(
            "Mi agenda",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onConfiguracion,
                modifier = Modifier.weight(1f)
            ) {
                Text("Configuración", maxLines = 1)
            }

            OutlinedButton(
                onClick = onChat,
                modifier = Modifier.weight(1f)
            ) { Text("Chat") }
            OutlinedButton(onClick = onAyuda, modifier = Modifier.weight(1f)) { Text("Ayuda") }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            listOf("Mes", "Semana", "Día").forEach { vista ->

                if (vistaSeleccionada == vista) {
                    Button(
                        onClick = { vistaSeleccionada = vista },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = 4.dp,
                            vertical = 8.dp
                        )
                    ) {
                        Text(
                            vista,
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { vistaSeleccionada = vista },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = 4.dp,
                            vertical = 8.dp
                        )
                    ) {
                        Text(
                            vista,
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        when (vistaSeleccionada) {

            "Mes" -> {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    OutlinedButton(
                        onClick = {
                            if (mes == 1) {
                                mes = 12
                                anio--
                            } else {
                                mes--
                            }

                            diaSeleccionado = diaSeleccionado.coerceAtMost(
                                diasDelMes(anio, mes)
                            )
                        },
                        modifier = Modifier.width(52.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("‹", fontSize = 28.sp)
                    }

                    Text(
                        "${nombresMeses[mes - 1]} $anio",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )

                    OutlinedButton(
                        onClick = {
                            if (mes == 12) {
                                mes = 1
                                anio++
                            } else {
                                mes++
                            }

                            diaSeleccionado = diaSeleccionado.coerceAtMost(
                                diasDelMes(anio, mes)
                            )
                        },
                        modifier = Modifier.width(52.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("›", fontSize = 28.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))

                VistaMensual(
                    anio = anio,
                    mes = mes,
                    diaSeleccionado = diaSeleccionado,
                    citas = citas,
                    onSeleccionarDia = {
                        diaSeleccionado = it
                    }
                )
            }

            "Semana" -> {

                VistaSemanal(
                    anio = anio,
                    mes = mes,
                    dia = diaSeleccionado,
                    citas = citas,
                    onSeleccionarFecha = { fecha ->
                        anio = fecha.substring(0, 4).toInt()
                        mes = fecha.substring(5, 7).toInt()
                        diaSeleccionado = fecha.substring(8, 10).toInt()
                    }
                )
            }

            "Día" -> {

                VistaDiaria(
                    fecha = fechaSeleccionada,
                    citas = citas,
                    onModificarCita = onModificarCita
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onNuevaCita,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Nueva cita")
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Citas del día seleccionado",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(8.dp))

        Text(fechaSeleccionada)

        val citasDelDia = citas.filter {
            it.fecha == fechaSeleccionada
        }

        if (citasDelDia.isEmpty()) {
            Text("No hay citas para este día")
        } else {
            citasDelDia.forEach { cita ->
                TarjetaCita(
                    cita = cita,
                    onModificar = { onModificarCita(cita) }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun VistaMensual(
    anio: Int,
    mes: Int,
    diaSeleccionado: Int,
    citas: List<Cita>,
    onSeleccionarDia: (Int) -> Unit
) {

    val dias = diasDelMes(anio, mes)
    val primerDia = diaSemana(anio, mes, 1)
    val totalCasillas = primerDia + dias

    Column {

        Row(Modifier.fillMaxWidth()) {
            nombresDias.forEach { nombre ->
                Text(
                    nombre.take(1),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        val filas = (totalCasillas + 6) / 7

        repeat(filas) { fila ->

            Row(Modifier.fillMaxWidth()) {

                repeat(7) { columna ->

                    val posicion = fila * 7 + columna
                    val numeroDia = posicion - primerDia + 1

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(62.dp)
                            .padding(2.dp)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        if (numeroDia in 1..dias) {

                            val fecha = crearFecha(anio, mes, numeroDia)
                            val tieneCitas = citas.any { it.fecha == fecha }

                            TextButton(
                                onClick = { onSeleccionarDia(numeroDia) },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(0.dp)
                            ) {

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {

                                    Text(
                                        numeroDia.toString(),
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )

                                    if (tieneCitas) {
                                        Text(
                                            "•",
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VistaSemanal(
    anio: Int,
    mes: Int,
    dia: Int,
    citas: List<Cita>,
    onSeleccionarFecha: (String) -> Unit
) {

    val fecha = diasTotales(anio, mes, dia)
    val lunes = fecha - diaSemana(anio, mes, dia)

    Column {

        Text(
            "Semana seleccionada",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        repeat(7) { desplazamiento ->

            val fechaDia = fechaDesdeDias(lunes + desplazamiento)
            val citasDia = citas.filter { it.fecha == fechaDia }

            OutlinedButton(
                onClick = { onSeleccionarFecha(fechaDia) },
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(Modifier.fillMaxWidth()) {

                    Text("${nombresDias[desplazamiento]} - $fechaDia")

                    Text(
                        if (citasDia.isEmpty()) {
                            "Sin citas"
                        } else {
                            "${citasDia.size} cita(s)"
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun VistaDiaria(
    fecha: String,
    citas: List<Cita>,
    onModificarCita: (Cita) -> Unit
) {

    val citasDia = citas
        .filter { it.fecha == fecha }
        .sortedBy { it.horaInicio }

    Column {

        Text(
            "Agenda del día",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        Text(fecha)

        Spacer(Modifier.height(12.dp))

        if (citasDia.isEmpty()) {
            Text("No hay citas programadas")
        } else {
            citasDia.forEach { cita ->
                TarjetaCita(
                    cita = cita,
                    onModificar = { onModificarCita(cita) }
                )
            }
        }
    }
}

@Composable
fun TarjetaCita(
    cita: Cita,
    onModificar: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline)
            .padding(12.dp)
    ) {

        Text(
            cita.titulo,
            style = MaterialTheme.typography.titleMedium
        )

        Text("${cita.horaInicio} - ${cita.horaFin}")

        if (cita.descripcion.isNotBlank()) {
            Text(cita.descripcion)
        }

        OutlinedButton(onClick = onModificar) {
            Text("Modificar cita")
        }
    }
}

fun crearFecha(anio: Int, mes: Int, dia: Int): String {
    return "$anio-${mes.toString().padStart(2, '0')}-${dia.toString().padStart(2, '0')}"
}

fun esBisiesto(anio: Int): Boolean {
    return anio % 400 == 0 || (anio % 4 == 0 && anio % 100 != 0)
}

fun diasDelMes(anio: Int, mes: Int): Int {
    return when (mes) {
        2 -> if (esBisiesto(anio)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
}

fun diasAntesDelAnio(anio: Int): Int {
    val anterior = anio - 1
    return 365 * anterior +
            anterior / 4 -
            anterior / 100 +
            anterior / 400
}

fun diasTotales(anio: Int, mes: Int, dia: Int): Int {
    var total = diasAntesDelAnio(anio)

    for (m in 1 until mes) {
        total += diasDelMes(anio, m)
    }

    return total + dia - 1
}

fun diaSemana(anio: Int, mes: Int, dia: Int): Int {
    return diasTotales(anio, mes, dia) % 7
}

fun fechaDesdeDias(dias: Int): String {
    var restante = dias
    var anio = 1

    while (true) {
        val diasAnio = if (esBisiesto(anio)) 366 else 365
        if (restante < diasAnio) break
        restante -= diasAnio
        anio++
    }

    var mes = 1

    while (true) {
        val diasMes = diasDelMes(anio, mes)
        if (restante < diasMes) break
        restante -= diasMes
        mes++
    }

    return crearFecha(anio, mes, restante + 1)
}

