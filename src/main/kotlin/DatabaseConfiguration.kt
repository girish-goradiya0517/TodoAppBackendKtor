package com.girish

import com.girish.data.db.DatabaseFactory
import io.ktor.server.application.*
import org.flywaydb.core.Flyway


fun Application.configureDatabase() {

    DatabaseFactory.init()
}
