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

            //TODO: Add external mysql manager
            config.addDefault("mysql.ip", "localhost")
            config.addDefault("mysql.port", "3306")
            config.addDefault("mysql.user", "root")
            config.addDefault("mysql.password", "")
            config.addDefault("mysql.database", "Mines")

            Mines.access.saveConfig()
        }
    }
}