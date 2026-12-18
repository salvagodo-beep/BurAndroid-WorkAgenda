package com.example.burandroid_workagenda

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "BURANDROID SYSTEMS - WorkAgenda"
    ) {
        App()
    }
}