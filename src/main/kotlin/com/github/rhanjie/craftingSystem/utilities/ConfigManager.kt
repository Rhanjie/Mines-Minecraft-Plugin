package com.github.rhanjie.craftingSystem.utilities

import com.github.rhanjie.craftingSystem.CraftingSystem
import org.bukkit.Material
import java.io.File
import org.bukkit.configuration.file.FileConfiguration

class ConfigManager {
    companion object {
        private var config: FileConfiguration = CraftingSystem.access.config

        fun get(id: String): Any? {
            return config.get(id)
        }

        fun loadAll() {
            val dataFolder = CraftingSystem.access.dataFolder

            if (!dataFolder.exists())
                dataFolder.mkdir()

            this.createDefaultConfigIfNotExist()
        }

        private fun createDefaultConfigIfNotExist() {
            config.options().copyDefaults(true)

            config.addDefault("MySQL.Hostname", "localhost")
            config.addDefault("MySQL.Port", "3306")
            config.addDefault("MySQL.Database", "fabled_kingdoms")
            config.addDefault("MySQL.Username", "root")
            config.addDefault("MySQL.Password", "")

            config.addDefault("Crafting.DefaultRemoveCost", 15)
            config.addDefault("Crafting.MaxAmountPerPlayer", 5)
            config.addDefault("Crafting.TaxHoursTime", 1)

            CraftingSystem.access.saveConfig()
        }
    }
}