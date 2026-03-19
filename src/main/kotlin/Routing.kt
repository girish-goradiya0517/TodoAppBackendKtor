package com.girish

import com.girish.network_response.ApiResponse
import com.girish.respository.TodoRepository
import com.girish.respository.UserRepository
import io.ktor.http.*
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.http.content.streamProvider
import io.ktor.server.application.*
import io.ktor.server.http.content.files
import io.ktor.server.http.content.static
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.io.File


fun Application.configureRouting() {

    install(CORS) {
        anyHost()
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Delete)
        allowHeader(HttpHeaders.ContentType)
    }


    val repository = UserRepository()
    val todoRepo = TodoRepository()

    routing {
        static("/uploads") {
            files("uploads")
        }
        get("/") {
            call.respondText("Hello Welcome To Ktor Server")
        }
        post("/init") {
            call.respondText("Hii i am Girish this is init")
        }
        userRoutes(repository)
        todoRoutes(todoRepo)
    }
}


fun Route.todoRoutes(repository: TodoRepository) {

    post("/todo/create") {
        val formParams = call.receiveParameters()
        val userId = formParams["userId"]?.toIntOrNull()
        val title = formParams["title"]
        val description = formParams["description"]

        if (userId == null || title == null  || description == null) {
            call.respond(HttpStatusCode.BadRequest, ApiResponse<Unit>(
                resCode = 0, resMsg = "Missing or invalid field", isError = true
            ))
            return@post
        }

        val todo = repository.insert(userId, title, description)

        todo?.let {
            call.respond(HttpStatusCode.OK, ApiResponse(
                resCode = 1, resMsg = "Todo created successfully", data = it
            ))
        } ?: call.respond(HttpStatusCode.InternalServerError, ApiResponse<Unit>(
            resCode = 0, resMsg = "Todo creation failed", isError = true
        ))
    }

    get("/todo/getAllTodo") {
        try {

            val userId = call.request.queryParameters["userId"]

            if (userId.isNullOrBlank()) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ApiResponse<Unit>(
                        resCode = 0,
                        resMsg = "Missing or invalid userId",
                        isError = true
                    )
                )
                return@get
            }

            val todos = repository.getAllTodoById(userId.toInt())
            call.respond(
                HttpStatusCode.OK,
                ApiResponse(
                    resCode = 1,
                    resMsg = "Fetched todos for userId: $userId",
                    data = todos
                )
            )

        } catch (e: Exception) {
            call.respond(
                HttpStatusCode.InternalServerError,
                ApiResponse<Unit>(
                    resCode = 0,
                    resMsg = "Failed: ${e.message}",
                    isError = true
                )
            )
        }
    }

    get("/todo/getTodo") {
        val todoId = call.request.queryParameters["todoId"]?.toIntOrNull()
        if (todoId == null) {
            call.respond(HttpStatusCode.BadRequest, ApiResponse<Unit>(
                resCode = 0, resMsg = "Invalid todoId", isError = true
            ))
            return@get
        }

        val todo = repository.getTodoById(todoId)

        todo?.let {
            call.respond(HttpStatusCode.OK, ApiResponse(
                resCode = 1, resMsg = "Todo fetched", data = it
            ))
        } ?: call.respond(HttpStatusCode.NotFound, ApiResponse<Unit>(
            resCode = 0, resMsg = "Todo not found", isError = true
        ))
    }

    post("/todo/update") {
        val formParams = call.receiveParameters()
        val todoId = formParams["todoId"]?.toIntOrNull()
        val title = formParams["title"]
        val description = formParams["description"]

        if (todoId == null || title == null || description == null) {
            call.respond(HttpStatusCode.BadRequest, ApiResponse<Unit>(
                resCode = 0, resMsg = "Missing fields", isError = true
            ))
            return@post
        }

        try {
            val result = repository.updateTodo(todoId, title, description)
            if (result > 0) {
                call.respond(HttpStatusCode.OK, ApiResponse<Unit>(
                    resCode = 1, resMsg = "Todo updated SuccessFully"
                ))
            } else {
                call.respond(HttpStatusCode.InternalServerError, ApiResponse<Unit>(
                    resCode = 0, resMsg = "Update failed", isError = true
                ))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            call.respond(HttpStatusCode.InternalServerError, ApiResponse<Unit>(
                resCode = 0, resMsg = "Error: ${e.message}", isError = true
            ))
        }

    }

    delete("/todo/delete") {
        val formParams = call.receiveParameters()
        val todoId = formParams["todoId"]?.toIntOrNull()

        if (todoId == null) {
            call.respond(HttpStatusCode.BadRequest, ApiResponse<Unit>(
                resCode = 0, resMsg = "Invalid todoId", isError = true
            ))
            return@delete
        }

        val todo = repository.getTodoById(todoId)
        if (todo == null) {
            call.respond(HttpStatusCode.NotFound, ApiResponse<Unit>(
                resCode = 0, resMsg = "Todo not found", isError = true
            ))
            return@delete
        }

        val result = repository.deleteTodoById(todo.id)
        if (result != null && result > 0) {
            call.respond(HttpStatusCode.OK, ApiResponse(
                resCode = 1, resMsg = "Todo deleted",data = result
            ))
        } else {
            call.respond(HttpStatusCode.InternalServerError, ApiResponse<Unit>(
                resCode = 0, resMsg = "Deletion failed", isError = true
            ))
        }
    }
}


fun Route.userRoutes(repository: UserRepository) {

    post("/user/login") {
        println("Calling user login API...")

        val formParams = call.receiveParameters()
        val email = formParams["email"]
        val password = formParams["password"]

        if (email.isNullOrBlank() || password.isNullOrBlank()) {
            return@post call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<Unit>(
                    resCode = HttpStatusCode.BadRequest.value,
                    resMsg = "Missing email or password",
                    isError = true
                )
            )
        }

        val user = repository.authenticateUser(email, password)

        user?.let {
            call.respond(
                HttpStatusCode.OK,
                ApiResponse(
                    resCode = HttpStatusCode.OK.value,
                    resMsg = "Login successful",
                    data = it
                )
            )
        } ?: call.respond(
            HttpStatusCode.Unauthorized,
            ApiResponse<Unit>(
                resCode = HttpStatusCode.Unauthorized.value,
                resMsg = "Invalid email or password",
                isError = true
            )
        )
    }

    post("/user/register") {
        println("Calling user registration API...")

        val multipart = call.receiveMultipart()

        var name: String? = null
        var age: String? = null
        var email: String? = null
        var password: String? = null
        var imagePath: String? = null

        multipart.forEachPart { part ->

            when (part) {

                is PartData.FormItem -> {
                    when (part.name) {
                        "name" -> name = part.value
                        "age" -> age = part.value
                        "email" -> email = part.value
                        "password" -> password = part.value
                    }
                }

                is PartData.FileItem -> {
                    if (part.name == "profile_image") {

                        val originalFileName = part.originalFileName ?: "image.jpg"

                        // ✅ Extract extension properly
                        val extension = originalFileName.substringAfterLast('.', "jpg")

                        // ✅ Clean filename (remove spaces & special chars)
                        val safeName = originalFileName
                            .substringBeforeLast('.')
                            .replace("[^A-Za-z0-9_]".toRegex(), "")

                        // ✅ Final filename: clean + timestamp + extension
                        val fileName = "${safeName}_${System.currentTimeMillis()}.$extension"

                        val uploadDir = File("uploads")
                        if (!uploadDir.exists()) uploadDir.mkdirs()

                        val file = File(uploadDir, fileName)

                        part.streamProvider().use { input ->
                            file.outputStream().buffered().use { output ->
                                input.copyTo(output)
                            }
                        }

                        // ✅ Store RELATIVE path (important for URL)
                        imagePath = "uploads/$fileName"

                        println("Saved file: $imagePath")
                    }
                }

                else -> {}
            }

            part.dispose()
        }

        // ✅ Validation
        if (name.isNullOrBlank() || age.isNullOrBlank() ||
            email.isNullOrBlank() || password.isNullOrBlank()
        ) {
            return@post call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<Unit>(
                    resCode = 0,
                    resMsg = "Missing or invalid fields",
                    isError = true
                )
            )
        }

        // ✅ Check existing user
        val existingUser = repository.getUserByEmail(email!!)
        if (existingUser != null) {
            return@post call.respond(
                HttpStatusCode.Conflict,
                ApiResponse<Unit>(
                    resCode = 0,
                    resMsg = "Email already registered",
                    isError = true
                )
            )
        }

        // ✅ Save user
        val user = repository.registerUser(
            name = name!!,
            age = age!!.toInt(),
            email = email!!,
            password = password!!,
            profileImage = imagePath // can be null (allowed)
        )

        user?.let {
            call.respond(
                HttpStatusCode.Created,
                ApiResponse(
                    resCode = 1,
                    resMsg = "User registered successfully",
                    data = it
                )
            )
        } ?: call.respond(
            HttpStatusCode.InternalServerError,
            ApiResponse<Unit>(
                resCode = 0,
                resMsg = "User registration failed",
                isError = true
            )
        )
    }

    /*post("/user/register") {
        println("Calling user registration API...")

        val formParams = call.receiveParameters()
        val name = formParams["name"]
        val age = formParams["age"]
        val email = formParams["email"]
        val password = formParams["password"]

        if (name.isNullOrBlank() || age.isNullOrBlank() || email.isNullOrBlank() || password.isNullOrBlank()) {
            return@post call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<Unit>(
                    resCode = HttpStatusCode.BadRequest.value,
                    resMsg = "Missing or invalid fields",
                    isError = true
                )
            )
        }

        val existingUser = repository.getUserByEmail(email)
        if (existingUser != null) {
            return@post call.respond(
                HttpStatusCode.Conflict,
                ApiResponse<Unit>(
                    resCode = HttpStatusCode.Conflict.value,
                    resMsg = "Email already registered",
                    isError = true
                )
            )
        }

        val user = repository.registerUser(name, age.toInt(), email, password,)
        user?.let {
            call.respond(
                HttpStatusCode.Created,
                ApiResponse(
                    resCode = HttpStatusCode.Created.value,
                    resMsg = "User registered successfully",
                    data = it
                )
            )
        } ?: call.respond(
            HttpStatusCode.InternalServerError,
            ApiResponse<Unit>(
                resCode = HttpStatusCode.InternalServerError.value,
                resMsg = "User registration failed",
                isError = true
            )
        )
    }*/

    get("/user/all") {
        try {
            val users = repository.getAllUser()
            call.respond(HttpStatusCode.OK, ApiResponse(
                resCode = 1, resMsg = "Fetched all users", data = users
            ))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, ApiResponse<Unit>(
                resCode = 0, resMsg = "Error: ${e.message}", isError = true
            ))
        }
    }

    get("/user") {
        val userId = call.request.queryParameters["userId"]?.toIntOrNull()
        if (userId == null) {
            call.respond(HttpStatusCode.BadRequest, ApiResponse<Unit>(
                resCode = 0, resMsg = "Invalid userId", isError = true
            ))
            return@get
        }

        val user = repository.getUserById(userId)

        user?.let {
            call.respond(HttpStatusCode.OK, ApiResponse(
                resCode = 1, resMsg = "User fetched", data = it
            ))
        } ?: call.respond(HttpStatusCode.NotFound, ApiResponse<Unit>(
            resCode = 0, resMsg = "User not found", isError = true
        ))
    }

    post("/user/update") {
        val formParams = call.receiveParameters()
        val userId = formParams["userId"]?.toIntOrNull()
        val name = formParams["name"]
        val age = formParams["age"]?.toIntOrNull()

        if (userId == null || name == null || age == null) {
            call.respond(HttpStatusCode.BadRequest, ApiResponse<Unit>(
                resCode = 0, resMsg = "Missing fields", isError = true
            ))
            return@post
        }

        val result = repository.updateUser(userId, name, age)
        if (result > 0) {
            call.respond(HttpStatusCode.OK, ApiResponse<Unit>(
                resCode = 1, resMsg = "User updated"
            ))
        } else {
            call.respond(HttpStatusCode.InternalServerError, ApiResponse<Unit>(
                resCode = 0, resMsg = "Update failed", isError = true
            ))
        }
    }

    delete("/user/delete") {
        val formParams = call.receiveParameters()
        val userID = formParams["userId"]?.toIntOrNull()

        if (userID == null) {
            call.respond(HttpStatusCode.BadRequest, ApiResponse<Unit>(
                resCode = 0, resMsg = "Invalid userId", isError = true
            ))
            return@delete
        }

        val result = repository.deleteUserById(userID)

        result?.let {
            call.respond(HttpStatusCode.OK, ApiResponse<Unit>(
                resCode = 1, resMsg = "User deleted"
            ))
        } ?: call.respond(HttpStatusCode.InternalServerError, ApiResponse<Unit>(
            resCode = 0, resMsg = "Deletion failed", isError = true
        ))
    }
}


