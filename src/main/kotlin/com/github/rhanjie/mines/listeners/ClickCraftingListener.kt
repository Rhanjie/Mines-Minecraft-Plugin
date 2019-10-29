package com.github.rhanjie.mines.listeners

import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.player.PlayerInteractEvent

class ClickCraftingListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onCraftingClick(event: PlayerInteractEvent) {
        val player = event.player
        val block = event.clickedBlock

        if (event.action != Action.RIGHT_CLICK_BLOCK || block == null || block.type == Material.CRAFTING_TABLE)
            return

        //TODO: If crafting is not registered or player is not specific kingdom member, just cancel
    }
}