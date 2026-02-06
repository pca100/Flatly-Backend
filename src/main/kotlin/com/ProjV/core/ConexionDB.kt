package com.ProjV.core

import org.jetbrains.exposed.sql.Database
import com.ProjV.data.*
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import io.github.cdimascio.dotenv.dotenv

val dotenv = dotenv {
    ignoreIfMissing = true // Para que no explote en Docker
}

object ConexionDB {
    //codigo modificado para que funcione tanto en el entorno de pruevas como en el servidor
    private val HOST = dotenv["DB_HOST"] ?: System.getenv("DB_HOST") ?: "localhost"
    
    private const val PORT = 3306
    private const val DATABASE = "app_pisos_gastos"
    private val USER = System.getenv("DB_USER") ?: "dam"
    private val PASSWORD = System.getenv("DB_PASSWORD") ?: error("DB_PASSWORD no configurada")

    private val URL get() = "jdbc:mysql://$HOST:$PORT/$DATABASE?useSSL=false&serverTimezone=Europe/Madrid&allowPublicKeyRetrieval=true"

    lateinit var db: Database

    fun conectar() {

        try {
            db = Database.connect(
                url = URL,
                driver = "com.mysql.cj.jdbc.Driver",
                user = USER,
                password = PASSWORD
            )
            println(" Conexión establecida con éxito en $HOST")

            // Verifica la conexión
            transaction(db) {
                exec("SELECT 1")
            }
            println(" Base de datos respondiendo correctamente")

        } catch (e: Exception) {
            println(" Error al conectar con la base de datos: ${e.message}")
            e.printStackTrace()
            throw e // Re-lanza la excepción para que Gradle la capture
        }


        transaction(db) {
            SchemaUtils.create(
                Usuarios,
                Propiedades,
                Tags,
                Hogares,
                Facturas
            )

            SchemaUtils.create(
                TagsDePropiedad,
                Favoritos,
                HouseholdMembers,
                BillSplits
            )

            SchemaUtils.create(PropertyImages)

            println("Esquemas verificados/creados correctamente.")
        }
    }
}