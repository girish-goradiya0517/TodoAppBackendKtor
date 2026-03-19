package com.girish.data.model.todo

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.`java-time`.datetime


object TodoTable : Table() {

    val id = integer("id").autoIncrement()
    val userId = integer("user_id")
    val title = varchar("title", 255)
    val description = text("description")
    val createdAt = datetime("createdAt")

    override val primaryKey = PrimaryKey(id)

}