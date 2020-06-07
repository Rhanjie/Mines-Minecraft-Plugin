package com.github.rhanjie.craftingSystem.listeners

import com.github.rhanjie.craftingSystem.utilities.UsefulMethods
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

        if (block.type == Material.CRAFTING_TABLE) {
            this.checkIfCraftingTableIsRegistered(event, block)
        }
    }

    private fun checkIfCraftingTableIsRegistered(event: BlockBreakEvent, block: Block) {
        val location = block.location

        val data = UsefulMethods.getCraftingFromLocation(location)
        if (data == null || !data.next())
            return

        val player = event.player
        player.sendMessage("${ChatColor.RED}Nie mozesz niszczyc stołu rzemieślniczego!")
        player.sendMessage("${ChatColor.RED}Użyj ${ChatColor.WHITE}/crafting remove${ChatColor.RED}, aby usunąć.")

        event.isCancelled = true
    }
}