
package com.example.burandroid_workagenda

import android.media.AudioManager
import android.media.ToneGenerator

actual fun reproducirSonidoAlerta() {
    val generador = ToneGenerator(
        AudioManager.STREAM_NOTIFICATION,
        100
    )

    generador.startTone(
        ToneGenerator.TONE_PROP_ACK,
        500
    )
}
