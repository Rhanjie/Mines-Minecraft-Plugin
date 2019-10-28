package com.github.rhanjie.mines.utilities

import com.github.rhanjie.mines.Mines
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldguard.protection.managers.RegionManager
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.ChatColor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class UsefulMethods {
    companion object {
        fun isPlayer(sender: CommandSender): Boolean {
            if (sender !is Player) {
                sender.sendMessage("${ChatColor.RED} Tej komendy może używać tylko gracz!")

                return false
            }

            return true
        }

        fun addNewMine(regionName: String) {

        }

        fun removeMineFromDatabase(regionName: String) {
            val databaseManager = Mines.access.databaseManager

            val reoveCraftingRecipes = "DELETE FROM mine_crafting_recipes WHERE region_name = ${regionName};"
            databaseManager.updateQuery().setQuery(reoveCraftingRecipes)!!.execute()

            val reoveCraftingsFromMine = "DELETE FROM mine_craftings WHERE region_name = ${regionName};"
            databaseManager.updateQuery().setQuery(reoveCraftingsFromMine)!!.execute()

            val reoveMineRegion = "DELETE FROM mine_regions WHERE region_name = ${regionName};"
            databaseManager.updateQuery().setQuery(reoveMineRegion)!!.execute()
        }
    }
}