package com.example.burandroid_workagenda

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.FileStorage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import java.io.File

fun crearDataStoreJvm(): DataStore<Preferences> {

    val directorio = File(
        System.getProperty("user.home"),
        ".burandroid-workagenda"
    )

    directorio.mkdirs()

    val archivo = File(
        directorio,
        NOMBRE_ARCHIVO_CHAT
    )

    return DataStoreFactory.create(
        storage = FileStorage(
            serializer = PreferencesFileSerializer,
            produceFile = { archivo }
        )
    )
}