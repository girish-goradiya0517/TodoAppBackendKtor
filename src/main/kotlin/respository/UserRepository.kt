package com.girish.respository

import com.girish.data.dao.UserDao
import com.girish.data.db.DatabaseFactory
import com.girish.data.model.user.User
import com.girish.data.model.user.UserTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.statements.InsertStatement

class UserRepository : UserDao {

    override suspend fun insert(name: String, age: Int, email: String, password: String): User? {
        var statement: InsertStatement<Number>? = null
        DatabaseFactory.dbQuery {
            statement = UserTable.insert { user ->
                user[UserTable.name] = name
                user[UserTable.age] = age
                user[UserTable.email] = email
                user[UserTable.password] = password
            }
        }
        return rowToUser(statement?.resultedValues?.get(0))
    }

    override suspend fun getAllUser(): List<User> =
        DatabaseFactory.dbQuery {
            UserTable.selectAll().mapNotNull {
                rowToUser(it)
            }
        }

    override suspend fun getUserById(userId: Int): User? =
        DatabaseFactory.dbQuery {
            UserTable.select { UserTable.userId.eq(userId) }
                .map {
                    rowToUser(it)
                }.singleOrNull()
        }

    override suspend fun deleteUserById(userId: Int): Int? =
      DatabaseFactory.dbQuery {
          UserTable.deleteWhere { UserTable.userId.eq(userId) }
      }

    override suspend fun updateUser(userId: Int, name: String, age: Int): Int =
        DatabaseFactory.dbQuery {
                UserTable.update({ UserTable.userId.eq(userId)}){ user->
                    user[UserTable.name] = name
                    user[UserTable.age] = age
                }
        }

    override suspend fun getUserByEmail(email: String): User? =
        DatabaseFactory.dbQuery {
            UserTable.select { UserTable.email eq email }
                .mapNotNull { rowToUser(it) }
                .singleOrNull()
        }

    override suspend fun registerUser(name: String, age: Int, email: String, password: String, profileImage: String?): User? {
        var statement: InsertStatement<Number>? = null
        DatabaseFactory.dbQuery {
            statement = UserTable.insert { user ->
                user[UserTable.name] = name
                user[UserTable.age] = age
                user[UserTable.email] = email
                user[UserTable.password] = password
                user[UserTable.profileImage] = profileImage
            }
        }
        return rowToUser(statement?.resultedValues?.get(0))
    }

    override suspend fun authenticateUser(email: String, password: String): User? =
        DatabaseFactory.dbQuery {
            UserTable
                .select { (UserTable.email eq email) and (UserTable.password eq password) }
                .mapNotNull { rowToUser(it) }
                .singleOrNull()
        }


    private fun rowToUser(row: ResultRow?): User? {
        if (row == null)
            return null
        return User(
            name = row[UserTable.name],
            age = row[UserTable.age],
            userId = row[UserTable.userId],
            email = row[UserTable.email],
            profileImage = row[UserTable.profileImage]
        )
    }
}