
@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.burandroid_workagenda

import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import kotlin.random.Random

private fun webAhora(): Long = js("BigInt(Date.now())")
private fun webIniciarGrabacion(
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
): Unit = js(
    """
    {
        if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
            onError("El navegador no permite acceder al micrófono.");
        } else {
            navigator.mediaDevices.getUserMedia({ audio: true })
                .then(function(stream) {
                    try {
                        const tipo = MediaRecorder.isTypeSupported("audio/webm;codecs=opus")
                            ? "audio/webm;codecs=opus"
                            : "";

                        const recorder = tipo
                            ? new MediaRecorder(stream, { mimeType: tipo })
                            : new MediaRecorder(stream);

                        const estado = {
                            stream: stream,
                            recorder: recorder,
                            chunks: []
                        };

                        window.__workAgendaGrabacion = estado;

                        recorder.ondataavailable = function(event) {
                            if (event.data && event.data.size > 0) {
                                estado.chunks.push(event.data);
                            }
                        };

                        recorder.start();
                        onSuccess("ok");
                    } catch (error) {
                        stream.getTracks().forEach(track => track.stop());
                        onError(String(error));
                    }
                })
                .catch(function(error) {
                    onError(String(error));
                });
        }
    }
    """
)

private fun webDetenerGrabacion(
    notaJson: String,
    id: String,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
): Unit = js(
    """
    {
        const estado = window.__workAgendaGrabacion;

        if (!estado) {
            onError("No hay ninguna grabación activa.");
        } else {
            estado.recorder.onstop = function() {
                const blob = new Blob(
                    estado.chunks,
                    { type: estado.recorder.mimeType || "audio/webm" }
                );

                estado.stream.getTracks().forEach(track => track.stop());
                window.__workAgendaGrabacion = null;

                const solicitud = indexedDB.open("WorkAgendaAudios", 2);

                solicitud.onupgradeneeded = function(event) {
                    const db = event.target.result;

                    if (!db.objectStoreNames.contains("audios")) {
                        db.createObjectStore("audios");
                    }

                    if (!db.objectStoreNames.contains("notas")) {
                        db.createObjectStore("notas");
                    }
                };

                solicitud.onsuccess = function(event) {
                    const db = event.target.result;
                    const transaccion = db.transaction(
                        ["audios", "notas"],
                        "readwrite"
                    );

                    transaccion.objectStore("audios").put(blob, id);
                    transaccion.objectStore("notas").put(notaJson, id);

                    transaccion.oncomplete = function() {
                        db.close();
                        onSuccess(id);
                    };

                    transaccion.onerror = function() {
                        db.close();
                        onError("No se pudo guardar la nota de voz.");
                    };
                };

                solicitud.onerror = function() {
                    onError("No se pudo abrir el almacenamiento de audios.");
                };
            };

            estado.recorder.stop();
        }
    }
    """
)

private fun webObtenerNotas(
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
): Unit = js(
    """
    {
        const solicitud = indexedDB.open("WorkAgendaAudios", 2);

        solicitud.onupgradeneeded = function(event) {
            const db = event.target.result;

            if (!db.objectStoreNames.contains("audios")) {
                db.createObjectStore("audios");
            }

            if (!db.objectStoreNames.contains("notas")) {
                db.createObjectStore("notas");
            }
        };

        solicitud.onsuccess = function(event) {
            const db = event.target.result;

            if (!db.objectStoreNames.contains("notas")) {
                db.close();
                onSuccess("[]");
                return;
            }

            const transaccion = db.transaction("notas", "readonly");
            const almacen = transaccion.objectStore("notas");
            const peticion = almacen.getAll();

            peticion.onsuccess = function() {
                onSuccess(JSON.stringify(peticion.result || []));
                db.close();
            };

            peticion.onerror = function() {
                db.close();
                onError("No se pudieron recuperar las notas de voz.");
            };
        };

        solicitud.onerror = function() {
            onError("No se pudo abrir el almacenamiento de notas.");
        };
    }
    """
)

private fun webReproducirAudio(
    id: String
): Unit = js(
    """
    {
        const solicitud = indexedDB.open("WorkAgendaAudios", 2);

        solicitud.onupgradeneeded = function(event) {
            const db = event.target.result;

            if (!db.objectStoreNames.contains("audios")) {
                db.createObjectStore("audios");
            }

            if (!db.objectStoreNames.contains("notas")) {
                db.createObjectStore("notas");
            }
        };

        solicitud.onsuccess = function(event) {
            const db = event.target.result;
            const transaccion = db.transaction("audios", "readonly");
            const peticion = transaccion.objectStore("audios").get(id);

            peticion.onsuccess = function() {
                if (peticion.result) {
                    if (window.__workAgendaReproductor) {
                        window.__workAgendaReproductor.pause();
                        URL.revokeObjectURL(
                            window.__workAgendaReproductor.src
                        );
                    }

                    const url = URL.createObjectURL(peticion.result);
                    const audio = new Audio(url);

                    window.__workAgendaReproductor = audio;

                    audio.onended = function() {
                        URL.revokeObjectURL(url);
                        window.__workAgendaReproductor = null;
                    };

                    audio.play().catch(function(error) {
                        console.error("Error reproduciendo audio:", error);
                    });
                } else {
                    console.error("No se encontró la nota de voz:", id);
                }

                db.close();
            };
        };
    }
    """
)

private fun webDetenerReproduccion(): Unit = js(
    """
    {
        const audio = window.__workAgendaReproductor;

        if (audio) {
            audio.pause();
            URL.revokeObjectURL(audio.src);
            window.__workAgendaReproductor = null;
        }
    }
    """
)

class GrabadorNotasVozWeb : GrabadorNotasVoz {

    private var salaActual: Int = 0
    private var autorActual: String = ""
    private var inicioGrabacion: Long = 0L
    private var grabando: Boolean = false

    override suspend fun iniciarGrabacion(
        salaId: Int,
        autor: String
    ): Boolean = suspendCoroutine { continuation ->

        if (grabando) {
            continuation.resume(false)
            return@suspendCoroutine
        }

        webIniciarGrabacion(
            onSuccess = {
                salaActual = salaId
                autorActual = autor
                inicioGrabacion = webAhora()
                grabando = true
                continuation.resume(true)
            },
            onError = { error ->
                continuation.resumeWithException(
                    IllegalStateException(error)
                )
            }
        )
    }

    override suspend fun detenerGrabacion(): NotaVoz? {
        if (!grabando) return null

        val duracion = (
                (webAhora() - inicioGrabacion) / 1000
                ).toInt()

        val id = "nota-${Random.nextLong()}-${inicioGrabacion}"

        val nota = NotaVoz(
            id = id,
            salaId = salaActual,
            autor = autorActual,
            nombreArchivo = id,
            duracionSegundos = duracion,
            fechaCreacion = webAhora()
        )

        val json = kotlinx.serialization.json.Json.encodeToString(
            NotaVoz.serializer(),
            nota
        )

        return suspendCoroutine { continuation ->

            webDetenerGrabacion(
                notaJson = json,
                id = id,
                onSuccess = {
                    grabando = false
                    continuation.resume(nota)
                },
                onError = { error ->
                    grabando = false
                    continuation.resumeWithException(
                        IllegalStateException(error)
                    )
                }
            )
        }
    }


    override suspend fun obtenerNotas(): List<NotaVoz> {
        return suspendCoroutine { continuation ->

            webObtenerNotas(
                onSuccess = { resultado ->
                    try {
                        val json = kotlinx.serialization.json.Json {
                            ignoreUnknownKeys = true
                        }

                        val notasJson =
                            json.decodeFromString<List<String>>(resultado)

                        val notas = notasJson.map { notaJson ->
                            json.decodeFromString<NotaVoz>(notaJson)
                        }

                        continuation.resume(notas)
                    } catch (error: Exception) {
                        continuation.resumeWithException(error)
                    }
                },
                onError = { error ->
                    continuation.resumeWithException(
                        IllegalStateException(error)
                    )
                }
            )
        }
    }


    override fun reproducir(nota: NotaVoz) {
        webReproducirAudio(nota.nombreArchivo)
    }

    override fun detenerReproduccion() {
        webDetenerReproduccion()
    }
}
