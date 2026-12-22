
package com.example.burandroid_workagenda

import java.io.File
import java.util.UUID
import javax.sound.sampled.AudioFileFormat
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.DataLine
import javax.sound.sampled.TargetDataLine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class GrabadorNotasVozDesktop : GrabadorNotasVoz {

    private val formato = AudioFormat(
        44100f,
        16,
        1,
        true,
        false
    )

    private val carpetaAudios = File(
        System.getProperty("user.home"),
        ".burandroid-workagenda/notas_voz"
    ).apply {
        mkdirs()
    }

    // Archivo permanente donde se guardan los metadatos.
    private val archivoMetadatos = File(
        carpetaAudios,
        "notas_voz.json"
    )

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private var lineaGrabacion: TargetDataLine? = null
    private var hiloGrabacion: Thread? = null
    private var archivoActual: File? = null
    private var inicioGrabacion: Long = 0L
    private var salaActual: Int = 0
    private var autorActual: String = ""

    private var reproductor: Clip? = null

    /**
     * Recupera los metadatos de las notas guardadas.
     */
    override suspend fun obtenerNotas(): List<NotaVoz> {
        if (!archivoMetadatos.exists()) {
            return emptyList()
        }

        return try {
            val contenido = archivoMetadatos.readText()

            if (contenido.isBlank()) {
                emptyList()
            } else {
                json.decodeFromString<List<NotaVoz>>(contenido)
                    .filter { File(it.nombreArchivo).exists() }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Guarda los metadatos de todas las notas.
     */
    private fun guardarNotas(notas: List<NotaVoz>) {
        val contenido = json.encodeToString(notas)

        val archivoTemporal = File(
            carpetaAudios,
            "notas_voz.tmp"
        )

        archivoTemporal.writeText(contenido)

        if (archivoMetadatos.exists()) {
            archivoMetadatos.delete()
        }

        if (!archivoTemporal.renameTo(archivoMetadatos)) {
            archivoMetadatos.writeText(contenido)
            archivoTemporal.delete()
        }
    }

    /**
     * Inicia una grabación.
     */
    override suspend fun iniciarGrabacion(
        salaId: Int,
        autor: String
    ): Boolean {

        if (lineaGrabacion != null) return false

        val archivo = File(
            carpetaAudios,
            "${UUID.randomUUID()}.wav"
        )

        return try {
            val informacion = DataLine.Info(
                TargetDataLine::class.java,
                formato
            )

            val linea = AudioSystem.getLine(
                informacion
            ) as TargetDataLine

            linea.open(formato)
            linea.start()

            archivoActual = archivo
            salaActual = salaId
            autorActual = autor
            inicioGrabacion = System.currentTimeMillis()
            lineaGrabacion = linea

            hiloGrabacion = Thread {
                try {
                    val flujo =
                        javax.sound.sampled.AudioInputStream(linea)

                    AudioSystem.write(
                        flujo,
                        AudioFileFormat.Type.WAVE,
                        archivo
                    )
                } catch (e: Exception) {
                    // La línea se cierra al detener la grabación.
                }
            }.apply {
                isDaemon = true
                start()
            }

            true

        } catch (e: Exception) {
            lineaGrabacion?.close()
            lineaGrabacion = null
            archivo.delete()
            false
        }
    }

    /**
     * Detiene la grabación y guarda audio y metadatos.
     */
    override suspend fun detenerGrabacion(): NotaVoz? {
        val linea = lineaGrabacion ?: return null
        val archivo = archivoActual ?: return null

        val duracion = (
                (System.currentTimeMillis() - inicioGrabacion) / 1000
                ).toInt()

        return try {
            linea.stop()
            linea.close()

            hiloGrabacion?.join(2000)

            if (!archivo.exists() || archivo.length() == 0L) {
                archivo.delete()
                null
            } else {
                val nota = NotaVoz(
                    id = UUID.randomUUID().toString(),
                    salaId = salaActual,
                    autor = autorActual,
                    nombreArchivo = archivo.absolutePath,
                    duracionSegundos = duracion,
                    fechaCreacion = System.currentTimeMillis()
                )

                // Incorporar la nueva nota al archivo permanente.
                val notasActuales = obtenerNotas()
                guardarNotas(notasActuales + nota)

                nota
            }

        } catch (e: Exception) {
            archivo.delete()
            null
        } finally {
            lineaGrabacion = null
            hiloGrabacion = null
            archivoActual = null
        }
    }

    /**
     * Reproduce una nota guardada.
     */
    override fun reproducir(nota: NotaVoz) {
        detenerReproduccion()

        try {
            val clip = AudioSystem.getClip()

            clip.open(
                AudioSystem.getAudioInputStream(
                    File(nota.nombreArchivo)
                )
            )

            clip.addLineListener { evento ->
                if (
                    evento.type ==
                    javax.sound.sampled.LineEvent.Type.STOP
                ) {
                    clip.close()

                    if (reproductor === clip) {
                        reproductor = null
                    }
                }
            }

            reproductor = clip
            clip.start()

        } catch (e: Exception) {
            reproductor?.close()
            reproductor = null
        }
    }

    /**
     * Detiene la reproducción actual.
     */
    override fun detenerReproduccion() {
        reproductor?.let {
            it.stop()
            it.close()
        }

        reproductor = null
    }
}
