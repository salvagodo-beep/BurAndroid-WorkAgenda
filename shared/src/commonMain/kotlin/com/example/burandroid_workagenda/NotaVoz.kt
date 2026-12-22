
package com.example.burandroid_workagenda

import kotlinx.serialization.Serializable

@Serializable
data class NotaVoz(
    val id: String,
    val salaId: Int,
    val autor: String,
    val nombreArchivo: String,
    val duracionSegundos: Int,
    val fechaCreacion: Long
)
