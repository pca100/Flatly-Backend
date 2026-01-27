package com.ProjV.domain

import kotlinx.serialization.Serializable

@Serializable
data class TagsDTO(
    val id: Long,
    val name: String,
)