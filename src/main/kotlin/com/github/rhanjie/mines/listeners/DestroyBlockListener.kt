package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.utilities.UsefulMethods
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent

class DestroyBlockListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onDestroyBlock(event: BlockBreakEvent) {
        val player = event.player
        val block = event.block

        val destroyNotAllowed: Boolean
        when (block.type) {
            Material.BEACON         -> destroyNotAllowed = this.checkIfBeaconIsMineHeart(event, block)
            Material.CRAFTING_TABLE -> destroyNotAllowed = this.checkIfCraftingTableIsRegistered(event, block)

            else -> destroyNotAllowed = false
        }

        if (destroyNotAllowed) {
            when (block.type) {
                Material.BEACON -> {
                    player.sendMessage("${ChatColor.RED}Nie mozesz niszczyc serca kopalni!")
                    player.sendMessage("Użyj ${ChatColor.GREEN}/mines remove${ChatColor.WHITE}, aby usunąć.")
                }

                Material.CRAFTING_TABLE -> {
                    player.sendMessage("${ChatColor.RED}Nie mozesz niszczyc zarejestrowanego stołu rzemieślniczego!")
                    player.sendMessage("Użyj ${ChatColor.GREEN}/mines rc${ChatColor.WHITE}, aby usunąć.")
                }
            }

            event.isCancelled = true
        }
    }

    //TODO: Not finished yet
    private fun checkIfBeaconIsMineHeart(event: BlockBreakEvent, block: Block): Boolean {
        val location = block.location
        //val data = UsefulMethods.getCraftingFromLocation(location)

        //if (data == null || !data.next())
        //    return false

        return false
    }

    private fun checkIfCraftingTableIsRegistered(event: BlockBreakEvent, block: Block): Boolean {
        val location = block.location
        val data = UsefulMethods.getCraftingFromLocation(location)

        if (data == null || !data.next())
            return false

        return true
    }
}