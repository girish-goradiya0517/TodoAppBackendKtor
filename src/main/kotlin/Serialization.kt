package com.girish


import io.ktor.server.resources.Resources

import io.ktor.serialization.gson.*
import io.ktor.server.application.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureSerialization() {

    install(CallLogging)

    install(ContentNegotiation) {
        gson {
            setPrettyPrinting()
        }

    }
    install(Resources)

    routing {
        get("/json/gson") {
                call.respond(mapOf("hello" to "Hi this is Hello From Ktor Server"))
        }
    }
}
