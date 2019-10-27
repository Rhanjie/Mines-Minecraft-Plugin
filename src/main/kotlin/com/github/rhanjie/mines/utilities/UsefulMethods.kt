package com.github.rhanjie.mines.utilities

import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldguard.protection.managers.RegionManager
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

        fun checkIfAreaHasNoRegions(regionManager: RegionManager, firstPosition: BlockVector3, secondPosition: BlockVector3) : Boolean {
            /*for ((name, region) in regionManager.regions) {
                for (point in region.points) {
                    point.x > firstPosition.blockX
                }
            }*/

            return true
        }
    }
}