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

            config.addDefault("Mine.Width", 16)
            config.addDefault("Mine.Height", 16)
            config.addDefault("Mine.MaxDistance", 50)
            config.addDefault("Mine.CreateCost", 200)
            config.addDefault("Mine.Tax", 50)

            config.addDefault("Mine.CreateCraftingTableCost", 25)
            config.addDefault("Mine.CraftingTableTax", 20)

            config.addDefault("Mine.TaxHoursTime", 2)

            //https://dev.bukkit.org/projects/supplies/pages/material-list
            config.addDefault("Recipes.TestRecipe",
                listOf("BREAD", "WOOD_PICKAXE", "SANDSTONE", "PAINTING"))

            config.addDefault("Recipes.Carpenter",
                listOf("FENCE", "SIGN", "STICK", "WOODEN_DOOR"))

            config.addDefault("Cooldown.STICK", 2)
            config.addDefault("Cooldown.WOODEN_DOOR", 60)
            config.addDefault("Cooldown.WOOD_AXE", 30)

            Mines.access.saveConfig()
        }
    }
}