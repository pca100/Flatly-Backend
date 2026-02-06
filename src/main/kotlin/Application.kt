package com.ProjV

import com.ProjV.core.ConexionDB
import com.ProjV.plugins.*
import io.ktor.server.application.Application
import io.ktor.server.routing.routing
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

// Cliente HTTP para hacer peticiones a Google
val httpClient = HttpClient(CIO) {
     install(ContentNegotiation) {
       json(Json {
         ignoreUnknownKeys = true
         prettyPrint = true
       })
     }
}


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
        // Cambiamos 'log' por 'println' para evitar errores de compilación
        println("ERROR CRÍTICO: No se pudo conectar a la DB: ${e.message}")
        e.printStackTrace()
    }

    configureSerialization() 
    configureSecurity()      
    configureRouting()

    // AÑADIR ESTAS 3 LÍNEAS AL PRINCIPIO
    val googleClientId = environment.config.property("google.clientId").getString()
    val googleClientSecret = environment.config.property("google.clientSecret").getString()
    val googleRedirectUri = environment.config.property("google.redirectUri").getString()

}