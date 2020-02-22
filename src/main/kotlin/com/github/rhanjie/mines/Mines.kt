package com.github.rhanjie.mines

import com.github.rhanjie.mines.commands.PluginCommands
import com.github.rhanjie.mines.listeners.*
import com.github.rhanjie.mines.utilities.ConfigManager
import com.github.rhanjie.mines.utilities.UsefulMethods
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

    val blocksToRemove = mutableListOf<Location>()
    val playersWithCooldown = mutableMapOf<UUID, LocalDateTime>()

    override fun onEnable() {
        access = this
        version = "1.3.1"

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
            Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "km clear")
        })

        playersWithCooldown.clear()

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

        val createMineRegionsListTable =
            "CREATE TABLE IF NOT EXISTS mine_regions(id int AUTO_INCREMENT NOT NULL PRIMARY KEY, " +
            "region_name varchar(100) not null, kingdom_id varchar(40) not null, world_uuid varchar(100) NOT NULL, " +
            "center_point_x int NOT NULL, center_point_y int NOT NULL, center_point_z int NOT NULL, " +
            "width int NOT NULL, height int NOT NULL, " +
            "created_at DATETIME NOT NULL, last_tax_date DATETIME NOT NULL, " +
            "KEY kingdom_id (kingdom_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createMineRegionsListTable)!!.execute()

        val createMineCraftingsListTable =
            "CREATE TABLE IF NOT EXISTS kingdom_craftings(id int AUTO_INCREMENT NOT NULL PRIMARY KEY, " +
            "kingdom_id varchar(100) NOT NULL, recipe_set varchar(60), tax_amount INT, " +
            "position_x INT NOT NULL, position_y INT NOT NULL, position_z INT NOT NULL, " +
            "created_at DATETIME NOT NULL, last_tax_date DATETIME NOT NULL) " +
            "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createMineCraftingsListTable)!!.execute()

        val createKingdomsExtendedListTable =
            "CREATE TABLE IF NOT EXISTS kingdoms_extended(id varchar(100) NOT NULL PRIMARY KEY NOT NULL, " +
            "max_crafting_table_amount INT) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createKingdomsExtendedListTable)!!.execute()

        /*
        SELECT kingdom_craftings.kingdom_id FROM kingdom_craftings INNER JOIN kingdoms_extended ON kingdoms_extended.id = kingdom_id WHERE kingdom_id = '21a41f2b-bd26-4864-b6c8-aec22c560792'
        HAVING COUNT(kingdom_craftings.id) < MAX(kingdoms_extended.max_crafting_table_amount)

        SELECT kingdom_craftings.kingdom_id FROM kingdoms_extended INNER JOIN kingdom_craftings ON kingdoms_extended.id = kingdom_craftings.kingdom_id WHERE kingdoms_extended.id = '21a41f2b-bd26-4864-b6c8-aec22c560792'
        HAVING COUNT(kingdom_craftings.id) >= MAX(kingdoms_extended.max_crafting_table_amount)
         */
    }

    private fun registerCommands() {
        this.getCommand("km")!!.setExecutor(PluginCommands())
    }

    private fun registerListeners() {
        val manager = this.server.pluginManager

        manager.registerEvents(ClickBlockListener(), this)
        manager.registerEvents(CraftListener(), this)
        manager.registerEvents(CraftCustomItemListener(), this)
        manager.registerEvents(DestroyBlockListener(), this)
        manager.registerEvents(PlayerJoinKingdomListener(), this)
        manager.registerEvents(PlayerLeaveKingdomListener(), this)
        manager.registerEvents(KingdomCreateListener(), this)
        manager.registerEvents(KingdomDeleteListener(), this)
        manager.registerEvents(LandUnclaimListener(), this)
        manager.registerEvents(ExplosionProtectListener(), this)
        manager.registerEvents(PlaceBlockListener(), this)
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