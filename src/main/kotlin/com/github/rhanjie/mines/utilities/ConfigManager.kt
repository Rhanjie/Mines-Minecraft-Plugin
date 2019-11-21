package com.github.rhanjie.mines.utilities

import com.github.rhanjie.mines.Mines
import org.bukkit.Material
import java.io.File
import org.bukkit.configuration.file.FileConfiguration

class ConfigManager {
    companion object {
        private var config: FileConfiguration = Mines.access.config

        fun get(id: String): Any? {
            return config.get(id)
        }

        fun loadAll() {
            val dataFolder = Mines.access.dataFolder

            if (!dataFolder.exists())
                dataFolder.mkdir()

            this.createDefaultConfigIfNotExist()
        }

        private fun createDefaultConfigIfNotExist() {
            config.options().copyDefaults(true)

            val savableBlocks = listOf(
                Material.GRASS_BLOCK.name, Material.DIRT.name, Material.BEACON.name,
                Material.STONE.name, Material.GRANITE.name, Material.DIORITE.name, Material.ANDESITE.name,
                Material.SAND.name, Material.SANDSTONE.name, Material.WATER.name, Material.LAVA.name)

            config.addDefault("MySQL.Hostname", "localhost")
            config.addDefault("MySQL.Port", "3306")
            config.addDefault("MySQL.Database", "fabled_kingdoms")
            config.addDefault("MySQL.Username", "root")
            config.addDefault("MySQL.Password", "")

            config.addDefault("Mine.Width", 16)
            config.addDefault("Mine.Height", 16)
            config.addDefault("Mine.MinDistance", 50)
            config.addDefault("Mine.MaxDistance", 150)
            config.addDefault("Mine.CreateCost", 200)
            config.addDefault("Mine.RemoveCost", 100)
            config.addDefault("Mine.ResetCost", 75)
            config.addDefault("Mine.Tax", 50)
            config.addDefault("Mine.TaxHoursTime", 1)
            config.addDefault("Mine.SavableBlocks", savableBlocks)

            config.addDefault("Crafting.CreateCost", 25)
            config.addDefault("Crafting.RemoveCost", 15)
            config.addDefault("Crafting.Tax", 20)

            //https://dev.bukkit.org/projects/supplies/pages/material-list
            config.addDefault("Recipes.TestRecipe",
                listOf("BREAD", "STICK", "SANDSTONE", "WOODEN_AXE"))

            config.addDefault("Cooldown.STICK", 2)
            config.addDefault("Cooldown.BREAD", 30)
            config.addDefault("Cooldown.WOODEN_AXE", 30)

            Mines.access.saveConfig()
        }
    }
}