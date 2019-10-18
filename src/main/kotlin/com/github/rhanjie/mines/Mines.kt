package com.github.rhanjie.mines

import com.github.rhanjie.mines.commands.PluginCommands
import com.github.rhanjie.mines.utilities.ConfigManager
import com.github.rhanjie.mines.utilities.database.DatabaseManager
import org.bukkit.plugin.java.JavaPlugin

class Mines : JavaPlugin() {
    companion object {
        lateinit var access: Mines
        lateinit var version: String
    }

    private lateinit var databaseManager: DatabaseManager

    override fun onEnable() {
        access = this
        version = "1.0-SNAPSHOT"

        ConfigManager.loadAll()

        this.initMySQL()
        this.registerCommands()
        this.registerListeners()
    }

    override fun onDisable() {

    }

    private fun initMySQL() {
        if (!this.isDatabaseDriverAvailable()) {
            System.err.println("JDBC driver unavailable!")
            this.server.pluginManager.disablePlugin(this)

            return
        }

        this.connectToDatabase()
    }

    private fun registerCommands() {
        this.getCommand("mines")!!.setExecutor(PluginCommands())
    }

    private fun registerListeners() {

    }

    private fun isDatabaseDriverAvailable(): Boolean {
        try {
            Class.forName("com.mysql.jdbc.Driver")

            return true
        }

        catch (exception: ClassNotFoundException) {
            exception.printStackTrace()

            return false
        }

    }

    private fun connectToDatabase() {
        val hostname = config.getString("MySQL.Hostname")
        val port = config.getString("MySQL.Port")
        val database = config.getString("MySQL.Database")
        val username = config.getString("MySQL.Username")
        val password = config.getString("MySQL.Password")

        if (hostname == null || port == null || database == null || username == null || password == null)
            return

        val connectionString = "jdbc:mysql://$hostname:$port/$database"
        databaseManager = DatabaseManager(connectionString, username, password)
    }
}