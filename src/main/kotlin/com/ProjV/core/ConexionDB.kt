package com.ProjV.core

import org.jetbrains.exposed.sql.Database
import com.ProjV.data.*
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import io.github.cdimascio.dotenv.dotenv

/**
 * Global dotenv instance for environment variable access
 *
 * This is configured to not throw an error if .env file is missing,
 * which allows the application to work with system environment variables
 * (useful for Docker and production deployments).
 */
val dotenv = dotenv {
    ignoreIfMissing = true
}

/**
 * Database connection manager for the application
 *
 * This object handles:
 * - Database connection configuration
 * - Schema creation/verification
 * - Connection pool management
 *
 * The connection parameters are read from environment variables
 * to support different environments (development, production).
 */
object ConexionDB {

    /**
     * Database host address
     * Priority: .env file > System environment > localhost default
     */
    private val HOST = dotenv["DB_HOST"]
        ?: System.getenv("DB_HOST")
        ?: "localhost"

    /** Database port (MySQL default: 3306) */
    private const val PORT = 3306

    /** Name of the database to connect to */
    private const val DATABASE = "app_pisos_gastos"

    /**
     * Database user
     * Priority: System environment > .env file > dam default
     */
    private val USER = System.getenv("DB_USER") ?: dotenv["DB_USER"] ?: "dam"

    /**
     * Database password
     * Priority: System environment > .env file > default password
     */
    private val PASSWORD = System.getenv("DB_PASSWORD") ?: dotenv["DB_PASSWORD"] ?: error("DB_PASSWORD no configurada")

    /**
     * JDBC connection URL with MySQL-specific parameters
     * - useSSL=false: Disable SSL for local development
     * - serverTimezone: Set to Europe/Madrid for proper datetime handling
     * - allowPublicKeyRetrieval: Required for MySQL 8.0+ authentication
     */
    private val URL get() = "jdbc:mysql://$HOST:$PORT/$DATABASE?useSSL=false&serverTimezone=Europe/Madrid&allowPublicKeyRetrieval=true"

    /** The Exposed database instance */
    lateinit var db: Database

    /**
     * Establishes database connection and verifies/creates schema
     *
     * This method:
     * 1. Creates the database connection
     * 2. Verifies the connection works (SELECT 1 test)
     * 3. Creates all required tables if they don't exist
     *
     * @throws SQLException if connection fails or schema creation fails
     */
    fun connect() {
        try {
            // Establish connection
            db = Database.connect(
                url = URL,
                driver = "com.mysql.cj.jdbc.Driver",
                user = USER,
                password = PASSWORD
            )
            println("Connection established successfully at $HOST")

            // Verify connection is working
            transaction(db) {
                exec("SELECT 1")
            }
            println("Database responding correctly")

        } catch (e: Exception) {
            println("Error connecting to database: ${e.message}")
            e.printStackTrace()
            throw e
        }

        // Create/verify schema
        transaction(db) {
            // Create main entity tables
            SchemaUtils.create(
                Users,           // User accounts (students, owners, admins)
                Properties,      // Rental property listings
                Tags,            // Property amenities/features
                Households,      // Expense-sharing groups
                Bills            // Shared bills/expenses
            )

            // Create junction/relationship tables
            SchemaUtils.create(
                PropertyTags,    // Many-to-many: Properties <-> Tags
                Favorites,       // Many-to-many: Users <-> Properties (bookmarks)
                HouseholdMembers, // Many-to-many: Households <-> Users
                BillSplits       // Many-to-many: Bills <-> Users (split amounts)
            )

            // Create supporting tables
            SchemaUtils.create(PropertyImages)  // Property photos

            println("Database schemas verified/created successfully")
        }
    }
}