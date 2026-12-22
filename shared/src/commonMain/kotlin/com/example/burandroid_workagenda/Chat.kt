package com.example.burandroid_workagenda

import kotlinx.serialization.Serializable

@Serializable
data class SalaChat(
    val id: Int,
    val nombre: String,
    val creador: String,
    val participantes: List<String> = emptyList(),
    val invitaciones: List<String> = emptyList()
)

@Serializable
data class MensajeChat(
    val id: Int,
    val salaId: Int,
    val autor: String,
    val texto: String
)