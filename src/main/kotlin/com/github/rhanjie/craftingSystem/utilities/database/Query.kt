package com.github.rhanjie.craftingSystem.utilities.database

import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException

abstract class Query(var database: DatabaseManager) {
    var query: String? = null
        private set

    var resultSet: ResultSet? = null
    var preparedStatement: PreparedStatement? = null

    abstract fun execute(): Boolean

    @Throws(SQLException::class)
    fun setQuery(query: String): PreparedStatement? {
        this.query = query
        this.preparedStatement = this.database.getConnection().prepareStatement(query, 1)
        return this.preparedStatement
    }
}
