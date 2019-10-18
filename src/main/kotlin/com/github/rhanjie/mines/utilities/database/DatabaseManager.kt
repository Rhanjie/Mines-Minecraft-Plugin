package com.github.rhanjie.mines.utilities.database

import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import org.bukkit.ChatColor

class DatabaseManager constructor(connectionString: String, user: String, password: String) {
    private lateinit var connection: Connection
    private var connectionString: String? = null
    private var user: String? = null
    private var password: String? = null

    init {
        this.setConnectionDetails(connectionString, user, password)

        this.reconnect()
    }

    fun setConnectionDetails(connectionString: String, user: String, password: String) {
        this.connectionString = connectionString
        this.user = user
        this.password = password
    }

    fun selectQuery(): Query {
        return SelectQuery(this)
    }

    fun updateQuery(): Query {
        return UpdateQuery(this)
    }

    @Throws(SQLException::class)
    fun getConnection(): Connection {
        if (this.connection.isClosed) {
            this.reconnect()
        }

        return this.connection
    }

    fun transaction(): Transaction {
        return Transaction(this.connection)
    }

    fun reconnect() {
        try {
            this.connection = DriverManager.getConnection(this.connectionString!!, this.user, this.password)
        }

        catch (exception: SQLException) {
            println("${ChatColor.RED}Couldn't connect to database! Plugin are not working properly!")

            exception.printStackTrace()
        }
    }
}