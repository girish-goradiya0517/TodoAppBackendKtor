package com.girish.data.db


import com.girish.data.model.todo.TodoTable
import com.girish.data.model.user.UserTable
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction


object DatabaseFactory {

    const val DATABASE_URL = "jdbc:mysql://localhost:3306/testdb"
    const val DATABASE_DRIVER = "com.mysql.cj.jdbc.Driver"
    const val DATABASE_USER = "root"
    const val DATABASE_PASSWORD = ""

    fun init() {

        println("Connecting to database: $DATABASE_URL")
        println("Using driver: $DATABASE_DRIVER")
        println("Using user: $DATABASE_USER")
        println("Using password: $DATABASE_PASSWORD")

        Database.connect(
            url = DATABASE_URL,
            driver = DATABASE_DRIVER,
            user = DATABASE_USER,
            password = DATABASE_PASSWORD
        )

        transaction {
            SchemaUtils.createMissingTablesAndColumns(UserTable,TodoTable)
        }
    }

    suspend fun <T> dbQuery(block: () -> T): T =
        withContext(Dispatchers.IO) {
            transaction {
                block()
            }
        }
}