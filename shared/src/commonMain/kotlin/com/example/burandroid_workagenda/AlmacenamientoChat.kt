package com.example.burandroid_workagenda

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AlmacenamientoChat(
    private val dataStore: DataStore<Preferences>
) {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    // Recuperar los mensajes de una sala.
    fun obtenerMensajes(salaId: Int): Flow<List<MensajeChat>> {

        val clave = stringPreferencesKey("mensajes_sala_$salaId")

        return dataStore.data.map { preferencias ->

            val contenido = preferencias[clave]

            if (contenido.isNullOrBlank()) {
                emptyList()
            } else {
                try {
                    json.decodeFromString<List<MensajeChat>>(contenido)
                } catch (e: Exception) {
                    emptyList()
                }
            }
        }
    }

    // Guardar un nuevo mensaje.
    suspend fun guardarMensaje(mensaje: MensajeChat) {

        val clave = stringPreferencesKey("mensajes_sala_${mensaje.salaId}")

        dataStore.edit { preferencias ->

            val contenidoActual = preferencias[clave]

            val mensajes = if (contenidoActual.isNullOrBlank()) {
                emptyList()
            } else {
                try {
                    json.decodeFromString<List<MensajeChat>>(contenidoActual)
                } catch (e: Exception) {
                    emptyList()
                }
            }

            val mensajesActualizados = mensajes + mensaje

            preferencias[clave] =
                json.encodeToString(mensajesActualizados)
        }
    }

    // Eliminar el historial de una sala.
    suspend fun eliminarMensajes(salaId: Int) {

        val clave = stringPreferencesKey("mensajes_sala_$salaId")

        dataStore.edit { preferencias ->
            preferencias.remove(clave)
        }
    }
}