package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.utilities.UsefulMethods
import org.bukkit.ChatColor
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.event.inventory.InventoryType.SlotType
import org.bukkit.event.inventory.InventoryType.WORKBENCH
import org.bukkit.inventory.ItemStack

class CraftListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onItemCraft(event: CraftItemEvent) {
        if (event.slotType != SlotType.RESULT)
            return

        if (event.inventory.type == InventoryType.CRAFTING) {
            event.isCancelled = true

            return
        }

        if (event.inventory.type != WORKBENCH ||
            event.currentItem == null ||
            event.inventory.location == null) {
            return
        }

        val player = event.whoClicked as Player
        val block = (event.inventory.location as Location).block

        if (block.type != Material.CRAFTING_TABLE)
            return

        val result = UsefulMethods.getCraftingFromLocation(block.location)

        result ?: return

        player.sendMessage(result.getString("region_name"))
        //TODO: Check if player can create that item (kingdom member, use suitable registed crafting table)
        //TODO: Check if player has no crafting cooldown

        //TODO: If created item, add cooldown

        val item = ItemStack(Material.STICK)

        if ((event.currentItem as ItemStack) != item) {
            event.isCancelled = true

            return
        }
    }
}