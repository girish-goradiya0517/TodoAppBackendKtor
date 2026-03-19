package com.girish.data.model.user

import org.jetbrains.exposed.sql.Column
import org.jetbrains.exposed.sql.Table

object UserTable : Table() {

    val userId:Column<Int> = integer("userId").autoIncrement()
    val name:Column<String> = varchar("name",512)
    val age:Column<Int> = integer("age")
    val email:Column<String> = varchar("email",512)
    val password:Column<String> = varchar("password",512)
    val profileImage = varchar("profile_image", 512).nullable()
    override val primaryKey: PrimaryKey = PrimaryKey(userId)
}