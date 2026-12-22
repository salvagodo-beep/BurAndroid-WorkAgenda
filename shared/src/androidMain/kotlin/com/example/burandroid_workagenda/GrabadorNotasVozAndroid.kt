
package com.example.burandroid_workagenda

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.util.Log
import java.io.File
import java.util.UUID
import android.os.Build

class GrabadorNotasVozAndroid(
    private val context: Context
) : GrabadorNotasVoz {

    companion object {
        private const val TAG = "NotasVozAndroid"
    }

    private var grabadora: MediaRecorder? = null
    private var reproductor: MediaPlayer? = null
    private var archivoActual: File? = null
    private var inicioGrabacion: Long = 0L
    private var salaActual: Int = 0
    private var autorActual: String = ""

    private val carpetaAudios = File(
        context.filesDir,
        "notas_voz"
    ).apply {
        mkdirs()
    }

    override suspend fun iniciarGrabacion(
        salaId: Int,
        autor: String
    ): Boolean {

        if (grabadora != null) return false

        val archivo = File(
            carpetaAudios,
            "${UUID.randomUUID()}.m4a"
        )

        return try {
            val nuevaGrabadora = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            nuevaGrabadora.setAudioSource(
                MediaRecorder.AudioSource.MIC
            )

            nuevaGrabadora.setOutputFormat(
                MediaRecorder.OutputFormat.MPEG_4
            )

            nuevaGrabadora.setAudioEncoder(
                MediaRecorder.AudioEncoder.AAC
            )

            nuevaGrabadora.setAudioEncodingBitRate(128000)
            nuevaGrabadora.setAudioSamplingRate(44100)
            nuevaGrabadora.setOutputFile(archivo.absolutePath)

            nuevaGrabadora.prepare()
            nuevaGrabadora.start()

            grabadora = nuevaGrabadora
            archivoActual = archivo
            salaActual = salaId
            autorActual = autor
            inicioGrabacion = System.currentTimeMillis()

            Log.d(TAG, "Grabación iniciada: ${archivo.absolutePath}")

            true

        } catch (e: Exception) {
            Log.e(TAG, "Error al iniciar grabación", e)

            archivo.delete()
            false
        }
    }

    override suspend fun detenerGrabacion(): NotaVoz? {
        val grabadoraActual = grabadora ?: return null
        val archivo = archivoActual ?: return null

        return try {
            grabadoraActual.stop()

            val duracion = (
                    (System.currentTimeMillis() - inicioGrabacion) / 1000
                    ).toInt()

            Log.d(
                TAG,
                "Grabación finalizada. Tamaño: ${archivo.length()} bytes"
            )

            if (!archivo.exists() || archivo.length() < 500) {
                Log.e(TAG, "Archivo de audio vacío o demasiado pequeño")
                archivo.delete()
                return null
            }

            NotaVoz(
                id = UUID.randomUUID().toString(),
                salaId = salaActual,
                autor = autorActual,
                nombreArchivo = archivo.absolutePath,
                duracionSegundos = duracion,
                fechaCreacion = System.currentTimeMillis()
            )

        } catch (e: Exception) {
            Log.e(TAG, "Error al detener grabación", e)
            archivo.delete()
            null

        } finally {
            try {
                grabadoraActual.release()
            } catch (e: Exception) {
                Log.e(TAG, "Error liberando grabadora", e)
            }

            grabadora = null
            archivoActual = null
        }
    }

    override fun reproducir(nota: NotaVoz) {
        detenerReproduccion()

        try {
            val archivo = File(nota.nombreArchivo)

            if (!archivo.exists() || archivo.length() == 0L) {
                Log.e(TAG, "No existe el archivo: ${nota.nombreArchivo}")
                return
            }

            Log.d(
                TAG,
                "Reproduciendo ${archivo.absolutePath}, ${archivo.length()} bytes"
            )

            val nuevoReproductor = MediaPlayer()

            nuevoReproductor.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )

            nuevoReproductor.setDataSource(archivo.absolutePath)

            nuevoReproductor.setOnPreparedListener { player ->
                Log.d(TAG, "Audio preparado. Iniciando reproducción")
                player.start()
            }

            nuevoReproductor.setOnCompletionListener { player ->
                Log.d(TAG, "Reproducción finalizada")
                player.release()

                if (reproductor === player) {
                    reproductor = null
                }
            }

            nuevoReproductor.setOnErrorListener { _, what, extra ->
                Log.e(
                    TAG,
                    "Error de reproducción. what=$what, extra=$extra"
                )

                reproductor?.release()
                reproductor = null

                true
            }

            reproductor = nuevoReproductor
            nuevoReproductor.prepareAsync()

        } catch (e: Exception) {
            Log.e(TAG, "Error al reproducir nota de voz", e)

            reproductor?.release()
            reproductor = null
        }
    }

    override fun detenerReproduccion() {
        reproductor?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al detener reproducción", e)
            } finally {
                it.release()
            }
        }

        reproductor = null
    }
}
