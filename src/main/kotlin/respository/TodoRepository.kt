package com.girish.respository

import com.girish.data.dao.TodoDao
import com.girish.data.db.DatabaseFactory
import com.girish.data.model.todo.Todo
import com.girish.data.model.todo.TodoTable
import com.girish.data.model.todo.TodoTable.id
import com.girish.data.model.todo.TodoTable.userId
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.statements.InsertStatement
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


class TodoRepository : TodoDao {

    override suspend fun insert(
        userId: Int,
        title: String,
        description: String
    ): Todo? {
        val currentDate = LocalDateTime.now()
        var statement: InsertStatement<Number>? = null
        DatabaseFactory.dbQuery {
            statement = TodoTable.insert { todo ->
                todo[TodoTable.userId] = userId
                todo[TodoTable.title] = title
                todo[TodoTable.description] = description
                todo[createdAt] = currentDate
            }
        }
        return rowToTodo(statement?.resultedValues?.get(0))
    }

    override suspend fun getAllTodo(): List<Todo> =
        DatabaseFactory.dbQuery {
            TodoTable.selectAll().mapNotNull { rowToTodo(it) }
        }

    override suspend fun getAllTodoById(userId: Int): List<Todo> {
        return DatabaseFactory.dbQuery {
            TodoTable
                .select { TodoTable.userId eq userId }
                .mapNotNull { rowToTodo(it) }
        }
    }

    override suspend fun getTodoById(todoID: Int): Todo? =
        DatabaseFactory.dbQuery {
            TodoTable.select { id eq todoID }
                .mapNotNull { rowToTodo(it) }
                .singleOrNull()
        }

    override suspend fun deleteTodoById(todoID: Int): Int? =
        DatabaseFactory.dbQuery {
            TodoTable.deleteWhere { id eq  todoID }
        }

    override suspend fun updateTodo(todoID: Int, title: String, description: String): Int =
        DatabaseFactory.dbQuery {
            TodoTable.update({ id eq todoID }) { todo ->
                todo[TodoTable.title] = title
                todo[TodoTable.description] = description
            }
        }
    }


private fun rowToTodo(row: ResultRow?): Todo? {
    if (row == null) return null

    val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    val createdAtString = row[TodoTable.createdAt].format(formatter)

    return Todo(
        id = row[id],
        userId = row[TodoTable.userId],
        title = row[TodoTable.title],
        description = row[TodoTable.description],
        createdAt = createdAtString
    )
}