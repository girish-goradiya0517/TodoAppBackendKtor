package com.girish.data.model.todo

import kotlinx.serialization.Serializable

@Serializable
data class Todo(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String,
    val createdAt: String
)
