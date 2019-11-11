package com.github.rhanjie.mines

import com.github.rhanjie.mines.commands.PluginCommands
import com.github.rhanjie.mines.listeners.*
import com.github.rhanjie.mines.utilities.ConfigManager
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.github.rhanjie.mines.utilities.cache.MineRegion
import com.github.rhanjie.mines.utilities.database.DatabaseManager
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.plugin.java.JavaPlugin
import java.time.LocalDateTime
import java.util.*

class Mines : JavaPlugin() {
    companion object {
        lateinit var access: Mines
        lateinit var version: String
    }

    lateinit var databaseManager: DatabaseManager
        private set

    val mineRegions = mutableMapOf<String, MineRegion>()
    val blocksToRemove = mutableListOf<Location>()
    val playersWithCooldown = mutableMapOf<UUID, LocalDateTime>()

    override fun onEnable() {
        access = this
        version = "1.0-SNAPSHOT"

        ConfigManager.loadAll()

        this.initMySQL()
        this.registerCommands()
        this.registerListeners()

        val minute = 1200L.toInt()
        this.server.scheduler.scheduleSyncRepeatingTask(this,
            { UsefulMethods.collectTaxes() }, 0L, (minute * 15).toLong())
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
            System.err.println("Cannot load mysql database!")
            this.pluginLoader.disablePlugin(this)

            return
        }

        val createMineRegionsListTable =
            "CREATE TABLE IF NOT EXISTS mine_regions(id int AUTO_INCREMENT NOT NULL PRIMARY KEY, " +
            "region_name varchar(255) not null, kingdom_id varchar(40) not null, world_uuid varchar(255) NOT NULL, " +
            "center_point_x int NOT NULL, center_point_y int NOT NULL, center_point_z int NOT NULL, " +
            "width int NOT NULL, height int NOT NULL," +
            "created_at DATETIME NOT NULL, last_tax_date DATETIME NOT NULL, " +
            "KEY kingdom_id (kingdom_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createMineRegionsListTable)!!.execute()

        val createMineCraftingsListTable =
            "CREATE TABLE IF NOT EXISTS kingdom_craftings(id int AUTO_INCREMENT NOT NULL PRIMARY KEY, " +
            "kingdom_id varchar(40) not null, " +
            "position_x int NOT NULL, position_y int NOT NULL, position_z int NOT NULL, " +
            "created_at DATETIME NOT NULL, last_tax_date DATETIME NOT NULL) " +
            "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createMineCraftingsListTable)!!.execute()

        //TODO: Remove table below and add json table in craftings list table
        val createMineCraftingRecipesListTable =
            "CREATE TABLE IF NOT EXISTS kingdom_crafting_recipes(id int AUTO_INCREMENT NOT NULL PRIMARY KEY, " +
            "crafting_id int not null, material_name varchar(40) not null, " +
            "KEY crafting_id (crafting_id), FOREIGN KEY (crafting_id) REFERENCES kingdom_craftings(id))" +
            "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createMineCraftingRecipesListTable)!!.execute()
    }

    private fun registerCommands() {
        this.getCommand("km")!!.setExecutor(PluginCommands())
    }

    private fun registerListeners() {
        val manager = this.server.pluginManager

        manager.registerEvents(ClickBlockListener(), this)
        manager.registerEvents(CraftListener(), this)
        manager.registerEvents(DestroyBlockListener(), this)
        manager.registerEvents(PlayerJoinKingdomListener(), this)
        manager.registerEvents(PlayerLeaveKingdomListener(), this)
        manager.registerEvents(KingdomDeleteListener(), this)
        manager.registerEvents(LandUnclaimListener(), this)
    }

    private fun isDatabaseDriverAvailable(): Boolean {
        return try {
            Class.forName("com.mysql.jdbc.Driver")

            true
        }

        catch (exception: ClassNotFoundException) {
            exception.printStackTrace()

            Bukkit.getPluginManager().disablePlugin(this)
            false
        }
    }

    private fun connectToDatabase(): Boolean {
        val hostname = config.getString("MySQL.Hostname")
        val port = config.getString("MySQL.Port")
        val database = config.getString("MySQL.Database")
        val username = config.getString("MySQL.Username")
        val password = config.getString("MySQL.Password")

        if (hostname == null || port == null || database == null || username == null || password == null) {
            Bukkit.getPluginManager().disablePlugin(this)

            return false

        }

        val connectionString = "jdbc:mysql://$hostname:$port/$database"
        databaseManager = DatabaseManager(connectionString, username, password)

        return true
    }
}