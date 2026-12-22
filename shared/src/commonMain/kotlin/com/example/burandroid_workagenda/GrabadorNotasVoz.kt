
package com.example.burandroid_workagenda

interface GrabadorNotasVoz {

    /**
     * Inicia la grabación de una nota de voz.
     * Devuelve true si la grabación comienza correctamente.
     */
    suspend fun iniciarGrabacion(
        salaId: Int,
        autor: String
    ): Boolean

    /**
     * Detiene la grabación y devuelve sus datos.
     */
    suspend fun detenerGrabacion(): NotaVoz?

    /**
     * Recupera las notas de voz guardadas.
     */
    suspend fun obtenerNotas(): List<NotaVoz> {
        return emptyList()
    }

    /**
     * Reproduce una nota de voz guardada.
     */
    fun reproducir(nota: NotaVoz)

    /**
     * Detiene la reproducción actual.
     */
    fun detenerReproduccion()
}
