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

            config.addDefault("Recipes.TestRecipe", listOf("OAK_PLANTS", "SPRUCE_PLANKS", "STICK", "WOODEN_DOOR"))

            Mines.access.saveConfig()
        }
    }
}