package com.ProjV

import com.ProjV.core.ConexionDB
import com.ProjV.plugins.*
import io.ktor.server.application.Application
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

fun main(args: Array<String>) {
    // El main solo debe arrancar el motor
    io.ktor.server.netty.EngineMain.main(args)
}

// Esta función es el corazón de tu App en Ktor
fun Application.module() {
    try {
        println("Iniciando conexión con la base de datos desde el módulo...")
        ConexionDB.conectar()
    } catch (e: Exception) {
        println("ERROR CRÍTICO: No se pudo conectar a la DB: ${e.message}")
        e.printStackTrace()
    }

    // Cliente HTTP para hacer peticiones a Google
    val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
            })
        }
    }

    configureSerialization()
    configureSecurity()
    configureRouting(httpClient) // Pasamos el httpClient
}