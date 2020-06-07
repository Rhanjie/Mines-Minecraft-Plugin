package com.github.rhanjie.craftingSystem

import com.github.rhanjie.craftingSystem.commands.PluginCommands
import com.github.rhanjie.craftingSystem.listeners.*
import com.github.rhanjie.craftingSystem.utilities.ConfigManager
import com.github.rhanjie.craftingSystem.utilities.UsefulMethods
import com.github.rhanjie.craftingSystem.utilities.database.DatabaseManager
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.plugin.java.JavaPlugin
import java.time.LocalDateTime
import java.util.*

class CraftingSystem : JavaPlugin() {
    companion object {
        lateinit var access: CraftingSystem
        lateinit var version: String
    }

    lateinit var databaseManager: DatabaseManager
        private set

    val blocksToRemove = mutableListOf<Location>()
    val playersWithOpenedCrafting = mutableMapOf<UUID, Location>()
    val playersWithCooldown = mutableMapOf<UUID, LocalDateTime>()

    override fun onEnable() {
        access = this
        version = "1.0"

        ConfigManager.loadAll()

        this.initMySQL()
        this.registerCommands()
        this.registerListeners()

        val minute = 1200L.toInt()
        this.server.scheduler.scheduleSyncRepeatingTask(this,
            { UsefulMethods.collectTaxes() }, 0L, (minute * 15).toLong())
    }

    fun reload() {
        Bukkit.getScheduler().runTask(this, Runnable {
            Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "crafting clear")
        })

        this.reloadConfig()
        ConfigManager.loadAll()

        this.initMySQL()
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

        val createMineCraftingsListTable =
            "CREATE TABLE IF NOT EXISTS craftings(id int AUTO_INCREMENT NOT NULL PRIMARY KEY, " +
            "owner_id varchar(100) NOT NULL, recipe_set varchar(60), tax_amount INT, " +
            "world varchar(100) NOT NULL, position_x INT NOT NULL, position_y INT NOT NULL, position_z INT NOT NULL, " +
            "created_at DATETIME NOT NULL, last_tax_date DATETIME NOT NULL) " +
            "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createMineCraftingsListTable)!!.execute()

        val createKingdomsExtendedListTable =
            "CREATE TABLE IF NOT EXISTS crafting_players(id varchar(100) NOT NULL PRIMARY KEY NOT NULL, " +
            "max_crafting_table_amount INT) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createKingdomsExtendedListTable)!!.execute()
    }

    private fun registerCommands() {
        this.getCommand("crafting")!!.setExecutor(PluginCommands())
    }

    private fun registerListeners() {
        val manager = this.server.pluginManager

        manager.registerEvents(ClickBlockListener(), this)
        manager.registerEvents(CraftListener(), this)
        manager.registerEvents(CraftCustomItemListener(), this)
        manager.registerEvents(DestroyBlockListener(), this)
        manager.registerEvents(ExplosionProtectListener(), this)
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