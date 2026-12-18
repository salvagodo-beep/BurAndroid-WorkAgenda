package com.example.burandroid_workagenda

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform