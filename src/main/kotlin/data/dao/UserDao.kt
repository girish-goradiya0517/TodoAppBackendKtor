package com.girish.data.dao

import com.girish.data.model.user.User

interface UserDao {

    suspend fun insert(
        name:String,
        age:Int,
        email:String,
        password:String
    ): User?

    suspend fun getAllUser():List<User>?

    suspend fun getUserById(userId:Int): User?

    suspend fun deleteUserById(userId:Int):Int?

    suspend fun updateUser(userId: Int,name:String,age: Int):Int

    suspend fun getUserByEmail(email: String): User?
    suspend fun registerUser(name: String, age: Int, email: String, password: String,profileImage: String?): User?
    suspend fun authenticateUser(email: String, password: String): User?

}