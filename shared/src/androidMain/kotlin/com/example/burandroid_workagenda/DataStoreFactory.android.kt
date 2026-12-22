package com.example.burandroid_workagenda

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.preferences.core.PreferencesFileSerializer

fun crearDataStoreAndroid(context: Context): DataStore<Preferences> {
    return DataStoreFactory.create(
        storage = FileStorage(
            serializer = PreferencesFileSerializer,
            produceFile = {
                context.filesDir.resolve(NOMBRE_ARCHIVO_CHAT)
            }
        )
    )
}