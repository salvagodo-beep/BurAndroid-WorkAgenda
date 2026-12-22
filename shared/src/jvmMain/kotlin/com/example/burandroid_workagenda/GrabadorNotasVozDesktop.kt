
package com.example.burandroid_workagenda

import java.io.File
import java.util.UUID
import javax.sound.sampled.AudioFileFormat
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.DataLine
import javax.sound.sampled.TargetDataLine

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

    private var lineaGrabacion: TargetDataLine? = null
    private var hiloGrabacion: Thread? = null
    private var archivoActual: File? = null
    private var inicioGrabacion: Long = 0L
    private var salaActual: Int = 0
    private var autorActual: String = ""

    private var reproductor: Clip? = null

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
                    val flujo = javax.sound.sampled.AudioInputStream(linea)

                    AudioSystem.write(
                        flujo,
                        AudioFileFormat.Type.WAVE,
                        archivo
                    )
                } catch (_: Exception) {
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
                NotaVoz(
                    id = UUID.randomUUID().toString(),
                    salaId = salaActual,
                    autor = autorActual,
                    nombreArchivo = archivo.absolutePath,
                    duracionSegundos = duracion,
                    fechaCreacion = System.currentTimeMillis()
                )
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
                if (evento.type == javax.sound.sampled.LineEvent.Type.STOP) {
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

    override fun detenerReproduccion() {
        reproductor?.let {
            it.stop()
            it.close()
        }
        reproductor = null
    }
}
