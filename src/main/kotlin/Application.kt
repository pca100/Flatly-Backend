package com.ProjV

import com.ProjV.core.ConexionDB
import com.ProjV.plugins.*
import io.ktor.server.application.Application

fun main(args: Array<String>) {
    // Main only starts the engine
    io.ktor.server.netty.EngineMain.main(args)
}

// This function is the heart of your Ktor App
fun Application.module() {
    try {
        println("Starting database connection from module...")
        ConexionDB.conectar()
    } catch (e: Exception) {
        println("CRITICAL ERROR: Could not connect to DB: ${e.message}")
        e.printStackTrace()
    }

    configureSerialization()
    configureSecurity()
    configureRouting()
}