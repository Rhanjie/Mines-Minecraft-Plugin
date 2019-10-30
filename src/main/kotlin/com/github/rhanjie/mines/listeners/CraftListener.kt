package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.songoda.kingdoms.manager.game.GameManagement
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

        //FABLED KINGDOMS VARIABLES
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null) {
            event.isCancelled = true
            return
        }

        val result = UsefulMethods.getCraftingAndRegionDataFromLocation(block.location)
        if (result == null || !result.next()) {
            event.isCancelled = true

            return
        }

        //val uuidOfCraftingTableOwner = UsefulMethods.getKingdomUuidFromCrafting(block.location)
        val uuidOfCraftingTableOwner = result.getString("mine_regions.kingdom_id")
        if (uuidOfCraftingTableOwner != kingdom.kingdomUuid.toString()) {
            player.sendMessage("Nie mozesz korzystac ze stolu rzemieslniczego innego krolestwa!")
            event.isCancelled = true

            return
        }

        /*val instance = Mines.access
        val regionName = "${kingdom.kingdomName}_mine_region"
        if (!instance.mineRegions.containsKey(regionName)) {
            val result = UsefulMethods.getCraftingFromLocation(block.location)

            result ?: return

            player.sendMessage(result.getString("region_name") + " vs $regionName")

            instance.mineRegions[]
            //TODO: Add new mine region element
        }

        val region = instance.mineRegions[kingdom.kingdomName]*/

        val craftingId = result.getInt("mine_craftings.id")
        val materials = UsefulMethods.getMaterialsFromCraftingId(craftingId)
        val itemType = (event.currentItem as ItemStack).type.toString()

        if (!materials.containsKey(itemType)) {
            player.sendMessage("${ChatColor.RED}W podanym stole rzemieślniczym nie możesz produkować danej rzeczy!")
            event.isCancelled = true

            return
        }

        //TODO: Check if player has no crafting cooldown
        //TODO: If created item, add cooldown
    }
}