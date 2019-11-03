package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.utilities.UsefulMethods
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.player.PlayerInteractEvent

class ClickBlockListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onCraftingClick(event: PlayerInteractEvent) {
        val player = event.player
        val block = event.clickedBlock

        if (event.action != Action.RIGHT_CLICK_BLOCK || block == null || block.type != Material.CRAFTING_TABLE)
            return

        //FABLED KINGDOMS VARIABLES
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null) {
            player.sendMessage("${ChatColor.RED}Nie mozesz korzystac ze stolu rzemieslniczego innego krolestwa!")
            player.isOp = true
            event.isCancelled = true

            return
        }

        val data = UsefulMethods.getCraftingFromLocation(block.location)
        if (data == null || !data.next()) {
            player.sendMessage("To tylko zwykły stół")
            event.isCancelled = true

            return
        }

        val kingdomUuid = data.getString("kingdom_id")
        if (kingdomUuid != kingdom.kingdomUuid.toString()) {
            player.sendMessage("${ChatColor.RED}Nie mozesz korzystac ze stolu rzemieslniczego innego krolestwa!")
            event.isCancelled = true

            return
        }
    }
}