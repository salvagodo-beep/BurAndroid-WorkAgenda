
package com.example.burandroid_workagenda

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Clock

/**
 * Comprueba qué citas comienzan dentro de los próximos cinco minutos.
 */
fun obtenerCitasParaAvisar(
    citas: List<Cita>,
    idsAvisados: Set<Int>
): List<Cita> {

    val ahora = Clock.System.now()
    val zonaHoraria = TimeZone.currentSystemDefault()

    return citas.filter { cita ->

        if (cita.id in idsAvisados) {
            false
        } else {
            try {
                val fecha = LocalDate.parse(cita.fecha)
                val hora = LocalTime.parse(cita.horaInicio)

                val fechaHoraCita = LocalDateTime(fecha, hora)
                val instanteCita = fechaHoraCita.toInstant(zonaHoraria)

                val diferenciaMilisegundos =
                    instanteCita.toEpochMilliseconds() -
                            ahora.toEpochMilliseconds()

                diferenciaMilisegundos in 1..300000

            } catch (_: IllegalArgumentException) {
                false
            }
        }
    }
}
