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

    lateinit var databaseManager: DatabaseManager
        private set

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

        if (!this.connectToDatabase()) {
            System.err.println("Cannot load to mysql database!")
            this.pluginLoader.disablePlugin(this)

            return
        }

        //TODO: Check kingdoms plugin's database and replace <SET_UP_THIS>
        val createLockedObjectsListTable =
            "CREATE TABLE IF NOT EXISTS mine_regions(id int AUTO_INCREMENT NOT NULL PRIMARY KEY, " +
            "region_name varchar(40) not null, kingdom_id integer not null, world_uuid varchar(255) NOT NULL, " +
            "first_point_x int NOT NULL, first_point_y int NOT NULL, first_point_z int NOT NULL, " +
            "second_point_x int NOT NULL, second_point_y int NOT NULL, second_point_z int NOT NULL, " +
            "created_at datetime NOT NULL, " +
            "KEY kingdom_id (kingdom_id), FOREIGN KEY (kingdom_id) REFERENCES <SET_UP_THIS>(id)) " +
            "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createLockedObjectsListTable)!!.execute()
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

    private fun connectToDatabase(): Boolean {
        val hostname = config.getString("MySQL.Hostname")
        val port = config.getString("MySQL.Port")
        val database = config.getString("MySQL.Database")
        val username = config.getString("MySQL.Username")
        val password = config.getString("MySQL.Password")

        if (hostname == null || port == null || database == null || username == null || password == null)
            return false

        val connectionString = "jdbc:mysql://$hostname:$port/$database"
        databaseManager = DatabaseManager(connectionString, username, password)

        return true
    }
}