package com.github.rhanjie.mines.utilities

import com.github.rhanjie.mines.Mines
import java.io.File
import org.bukkit.configuration.file.FileConfiguration

class ConfigManager {
    companion object {
        private var config: FileConfiguration = Mines.access.config
        private var messagesFile: File? = null

        fun get(id: String): Any? {
            return config.get(id)
        }

        fun loadAll() {
            val dataFolder = Mines.access.dataFolder

            if (!dataFolder.exists())
                dataFolder.mkdir()

            this.messagesFile = File(dataFolder.absolutePath, "messages.yml")

            this.createDefaultConfigIfNotExist()
        }

        private fun createDefaultConfigIfNotExist() {
            config.options().copyDefaults(true)

            config.addDefault("MySQL.Hostname", "localhost")
            config.addDefault("MySQL.Port", "3306")
            config.addDefault("MySQL.Database", "Mines")
            config.addDefault("MySQL.Username", "root")
            config.addDefault("MySQL.Password", "")

            config.addDefault("Mine.Width", 100)
            config.addDefault("Mine.Height", 100)
            config.addDefault("Mine.CreateCost", 200)
            config.addDefault("Mine.Tax", 50)

            config.addDefault("Mine.CreateCraftingTableCost", 25)
            config.addDefault("Mine.CraftingTableTax", 20)

            config.addDefault("Mine.TaxHoursTime", 2)

            config.addDefault("Recipes.TestRecipe",
                mapOf("OAK_PLANTS" to 5, "SPRUCE_PLANKS" to 5, "STICK" to 2, "WOODEN_DOOR" to 60))

            Mines.access.saveConfig()
        }
    }
}