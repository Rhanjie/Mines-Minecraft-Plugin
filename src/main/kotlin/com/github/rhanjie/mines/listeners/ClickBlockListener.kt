package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.ChatColor
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.player.PlayerInteractEvent
import java.util.*

class ClickBlockListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onCraftingClick(event: PlayerInteractEvent) {
        val player = event.player
        val block = event.clickedBlock

        if (event.action != Action.RIGHT_CLICK_BLOCK || block == null)
            return

        Mines.access.playersWithOpenedCrafting.remove(player.uniqueId)

        when (block.type) {
            Material.BEACON         -> this.manageClickIfBeacon(event, player, block.location)
            Material.CRAFTING_TABLE -> this.manageClickIfCraftingTable(event, player, block)

            else -> return
        }
    }

    private fun manageClickIfBeacon(event: PlayerInteractEvent, player: Player, location: Location) {
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        val data = UsefulMethods.getMineFromBeaconLocation(location)
        if (data != null && data.next()) {
            event.isCancelled = true

            val kingdomUuid = data.getString("kingdom_id")
            if (kingdom != null && kingdom.kingdomUuid.toString() == kingdomUuid && kingdom.king == player.uniqueId) {
                val width = data.getInt("width")
                val height = data.getInt("height")

                val config = Mines.access.config
                val tax = config.getInt("Mine.Tax")
                val time = config.getInt("Mine.TaxHoursTime")
                val resetCost = config.getInt("Mine.ResetCost")
                val removeCost = config.getInt("Mine.RemoveCost")

                player.sendMessage("${ChatColor.AQUA}--- Informacje o twojej kopalni ---")
                player.sendMessage("${ChatColor.GOLD}Wielkość: ${ChatColor.WHITE}${width}x${height}")
                player.sendMessage("${ChatColor.GOLD}Podatek: ${ChatColor.WHITE}$tax${ChatColor.GOLD}/${ChatColor.WHITE}$time godzin(y)")
                player.sendMessage("${ChatColor.GOLD}Koszt zresetowania terenu: ${ChatColor.WHITE}$resetCost")
                player.sendMessage("${ChatColor.GOLD}Koszt usunięcia kopalni: ${ChatColor.WHITE}$removeCost")

                return
            }

            val kingdomManager = GameManagement.getKingdomManager()
            val uuid = UUID.fromString(kingdomUuid)
            val name = kingdomManager.kingdomList[uuid]?.kingdomName

            player.sendMessage("${ChatColor.WHITE}To jest serce kopalni królestwa ${ChatColor.GOLD}$name")
        }
    }

    private fun manageClickIfCraftingTable(event: PlayerInteractEvent, player: Player, block: Block) {
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null) {
            player.sendMessage("${ChatColor.RED}Nie mozesz korzystac ze stolu rzemieslniczego!")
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

        Mines.access.playersWithOpenedCrafting[player.uniqueId] = block.location
    }
}