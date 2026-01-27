package com.ProjV.security

import org.mindrot.jbcrypt.BCrypt

object PasswordManager {
    fun hash(password: String): String = BCrypt.hashpw(password, BCrypt.gensalt())

    fun verify(password: String, hashed: String): Boolean = BCrypt.checkpw(password, hashed)
}