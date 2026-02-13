package com.ProjV.firebase

import io.github.cdimascio.dotenv.dotenv
import kotlinx.serialization.Serializable

// Load environment variables
private val dotenv = dotenv {
    ignoreIfMissing = true
}

/**
 * Firebase configuration for authentication
 *
 * SECURITY NOTICE:
 * - API keys are loaded from environment variables (.env file or system)
 * - NEVER commit API keys directly in code
 * - Always add .env to .gitignore
 *
 * Required environment variables:
 * - FIREBASE_API_KEY: Your Web API Key from Firebase Console
 * - FIREBASE_PROJECT_ID: Your Firebase project ID
 *
 * To set up:
 * 1. Create a .env file in project root
 * 2. Add: FIREBASE_API_KEY=your_actual_key_here
 * 3. Add: FIREBASE_PROJECT_ID=your_project_id
 * 4. Ensure .env is in .gitignore
 */
object FirebaseConfig {

    /**
     * Firebase Web API Key
     *
     * This key is required for authentication requests.
     * Get it from: Firebase Console -> Project Settings -> General -> Web API Key
     *
     * @throws IllegalStateException if the key is not configured
     */
    val FIREBASE_API_KEY: String = dotenv["FIREBASE_API_KEY"]
        ?: System.getenv("FIREBASE_API_KEY")
        ?: throw IllegalStateException(
            """
            FIREBASE_API_KEY is not configured!
            
            Please set it in one of these ways:
            1. Create a .env file with: FIREBASE_API_KEY=your_key_here
            2. Set system environment variable: export FIREBASE_API_KEY=your_key_here
            3. Set in Docker: Add to docker-compose.yml environment section
            
            Get your API key from:
            Firebase Console -> Project Settings -> General -> Web API Key
            """.trimIndent()
        )

    /**
     * Firebase Project ID
     *
     * This identifies your Firebase project.
     * Get it from: Firebase Console -> Project Settings -> General -> Project ID
     */
    val PROJECT_ID: String = dotenv["FIREBASE_PROJECT_ID"]
        ?: System.getenv("FIREBASE_PROJECT_ID")
        ?: "flutter-chat-pca"  // Default fallback (will work for this specific project)

    /**
     * Firebase Authentication REST API base URL
     *
     * This is a constant Google endpoint and does not need to be configured.
     */
    const val FIREBASE_AUTH_URL = "https://identitytoolkit.googleapis.com/v1"
}

/**
 * Request DTO for verifying a Firebase ID token
 *
 * The frontend sends this after the user authenticates with Firebase
 * (Google Sign-In, Apple Sign-In, etc.)
 */
@Serializable
data class FirebaseTokenRequest(
    /** The ID token received from Firebase Authentication on the client */
    val idToken: String
)

/**
 * User information extracted from a verified Firebase token
 *
 * This data is returned by Firebase after successfully verifying
 * the ID token sent by the frontend.
 */
@Serializable
data class FirebaseUser(
    /** Unique Firebase user ID */
    val uid: String,

    /** User's email address */
    val email: String,

    /** User's display name (may be null) */
    val name: String? = null,

    /** URL to user's profile picture (may be null) */
    val picture: String? = null,

    /** Whether the email has been verified */
    val emailVerified: Boolean = false
)

/**
 * Response after verifying a Firebase ID token
 *
 * Contains either the verified user data or an error message.
 */
@Serializable
data class FirebaseTokenVerificationResponse(
    /** Whether the token was valid */
    val valid: Boolean,

    /** User data if token was valid */
    val user: FirebaseUser? = null,

    /** Error message if token was invalid */
    val error: String? = null
)