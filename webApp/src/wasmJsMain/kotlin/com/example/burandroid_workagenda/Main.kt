
package com.example.burandroid_workagenda

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val grabadorNotasVoz = GrabadorNotasVozWeb()

    ComposeViewport(document.body!!) {
        App(
            grabadorNotasVoz = grabadorNotasVoz
        )
    }
}
