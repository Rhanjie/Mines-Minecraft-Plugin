package com.github.rhanjie.mines

import com.github.rhanjie.mines.commands.PluginCommands
import com.github.rhanjie.mines.utilities.ConfigManager
import com.github.rhanjie.mines.utilities.TableManager
import org.bukkit.plugin.java.JavaPlugin
//import us.siglerdev.sigler.MySQLManager

class Mines : JavaPlugin() {
    companion object {
        lateinit var access: Mines
        lateinit var version: String
    }

    lateinit var table: TableManager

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
        val hostname = config.getString("MySQL.Hostname")
        val port = config.getString("MySQL.Port")
        val database = config.getString("MySQL.Database")
        val username = config.getString("MySQL.Username")
        val password = config.getString("MySQL.Password")

        //MySQLManager.i.updateConnectionInfo(hostname, port, database, username, password)
        var table = TableManager() //Means MySQL is enabled and we can go through with it
    }

    private fun registerCommands() {
        this.getCommand("mines")!!.setExecutor(PluginCommands())
    }

    private fun registerListeners() {

    }
}