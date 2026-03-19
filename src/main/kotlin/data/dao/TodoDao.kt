package com.girish.data.dao

import com.girish.data.model.todo.Todo

interface TodoDao {

    suspend fun insert(
        userId: Int,
        title: String,
        description: String,
    ): Todo?

    suspend fun getAllTodo():List<Todo>?

    suspend fun getAllTodoById(userId: Int):List<Todo>?

    suspend fun getTodoById(todoID:Int): Todo?

    suspend fun deleteTodoById(todoID:Int):Int?

    suspend fun updateTodo(todoID: Int,title:String,description: String):Int
}