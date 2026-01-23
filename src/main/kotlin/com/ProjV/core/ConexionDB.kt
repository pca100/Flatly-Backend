package com.ProjV.core

import org.jetbrains.exposed.sql.Database
import com.ProjV.data.*
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object ConexionDB {
    // Parámetros de conexión al servidor de base de datos
    private const val HOST = "localhost"
    private const val PORT = 3306
    private const val DATABASE = "app_pisos_gastos" // Nombre de nuestra BD
    private const val USER = "dam"
    private const val PASSWORD = "Dam2526"

    private val URL = "jdbc:mysql://$HOST:$PORT/$DATABASE?useSSL=false&serverTimezone=Europe/Madrid"

    lateinit var db: Database

    fun conectar() {

        try {
            // Establece la conexión a través de Exposed
            db = Database.connect(
                url = URL,
                user = USER,
                password = PASSWORD
            )
            println("Conexión establecida con éxito en $HOST")
        } catch (e: Exception) {
            println("Error al conectar con la base de datos: ${e.message}")
        }
        transaction(db) {
            // Crea la tabla 'Usuarios' (y cualquier otra tabla que definamos e importemos)
            SchemaUtils.create(Usuarios)
            println("Esquema de la tabla 'Usuarios' verificado/creado.")
        }
    }
}