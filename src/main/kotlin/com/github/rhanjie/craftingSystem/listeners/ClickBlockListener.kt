package com.github.rhanjie.craftingSystem.listeners

import com.github.rhanjie.craftingSystem.CraftingSystem
import com.github.rhanjie.craftingSystem.utilities.UsefulMethods
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent

class ClickBlockListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onCraftingClick(event: PlayerInteractEvent) {
        val player = event.player
        val block = event.clickedBlock

        if (event.action != Action.RIGHT_CLICK_BLOCK || block == null) {
            return
        }

        CraftingSystem.access.playersWithOpenedCrafting.remove(player.uniqueId)

        if (block.type == Material.CRAFTING_TABLE) {
            this.manageClick(event, player, block)
        }
    }

    private fun manageClick(event: PlayerInteractEvent, player: Player, block: Block) {
        //TODO: Check if player has permission on the area

        val data = UsefulMethods.getCraftingFromLocation(block.location)
        if (data == null || !data.next()) {
            player.sendMessage("Ten stół jest zaniedbany i bezpański!")
            event.isCancelled = true

            return
        }

        CraftingSystem.access.playersWithOpenedCrafting[player.uniqueId] = block.location
    }
}