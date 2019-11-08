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
        val block = event.block

        when (block.type) {
            Material.BEACON         -> this.checkIfBeaconIsMineHeart(event, block)
            Material.CRAFTING_TABLE -> this.checkIfCraftingTableIsRegistered(event, block)

            else -> return
        }
    }

    private fun checkIfBeaconIsMineHeart(event: BlockBreakEvent, block: Block) {
        val location = block.location

        val data = UsefulMethods.getMineFromBeaconLocation(location)
        if (data == null || !data.next())
            return

        val player = event.player
        player.sendMessage("${ChatColor.RED}Nie mozesz niszczyc serca kopalni!")
        player.sendMessage("${ChatColor.RED}Użyj ${ChatColor.WHITE}/km remove mine${ChatColor.RED}, aby usunąć.")

        event.isCancelled = true
    }

    private fun checkIfCraftingTableIsRegistered(event: BlockBreakEvent, block: Block) {
        val location = block.location

        val data = UsefulMethods.getCraftingFromLocation(location)
        if (data == null || !data.next())
            return

        val player = event.player
        player.sendMessage("${ChatColor.RED}Nie mozesz niszczyc zarejestrowanego stołu rzemieślniczego!")
        player.sendMessage("${ChatColor.RED}Użyj ${ChatColor.WHITE}/km remove crafting${ChatColor.RED}, aby usunąć.")

        event.isCancelled = true
    }
}