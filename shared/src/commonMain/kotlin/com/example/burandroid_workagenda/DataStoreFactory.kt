package com.example.burandroid_workagenda

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Storage
import androidx.datastore.preferences.core.Preferences

fun crearDataStore(
    storage: Storage<Preferences>
): DataStore<Preferences> {
    return DataStoreFactory.create(storage = storage)
}

internal const val NOMBRE_ARCHIVO_CHAT = "workagenda_chat.preferences_pb"