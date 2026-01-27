package com.ProjV.data

import org.jetbrains.exposed.sql.Table

object Tags : Table("tags") {
    val id = long("id").autoIncrement()
    val nombreTag = varchar("name", 120)

    override val primaryKey = PrimaryKey(id)
}

