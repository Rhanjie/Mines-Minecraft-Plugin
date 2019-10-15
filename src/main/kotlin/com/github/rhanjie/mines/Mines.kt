package com.github.rhanjie.mines

import com.github.rhanjie.mines.commands.PluginCommands
import com.github.rhanjie.mines.utilities.ConfigManager
import org.bukkit.plugin.java.JavaPlugin

class Mines : JavaPlugin() {
    companion object {
        lateinit var access: Mines
        lateinit var version: String
    }

    override fun onEnable() {
        access = this
        version = "1.0-SNAPSHOT"

        ConfigManager.loadAll()

        this.registerCommands()
        this.registerListeners()
    }

    override fun onDisable() {

    }

    private fun registerCommands() {
        this.getCommand("mines")!!.setExecutor(PluginCommands())
    }

    private fun registerListeners() {

    }
}