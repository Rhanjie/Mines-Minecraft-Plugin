package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.songoda.kingdoms.manager.game.GameManagement
import nl.knokko.customitems.plugin.CustomItemsPlugin
import org.bukkit.ChatColor
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.CraftingInventory
import java.time.Duration
import java.time.LocalDateTime

class CraftCustomItemListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onCustomItemCraft(event: InventoryClickEvent) {
        val inventory = event.clickedInventory
        inventory ?: return

        if (event.inventory.type == InventoryType.CRAFTING) {
            event.isCancelled = true

            return
        }

        if (event.inventory.type != InventoryType.WORKBENCH ||
            event.currentItem == null ||
            event.inventory.location == null ||
            event.slotType != InventoryType.SlotType.RESULT) {
            return
        }

        val craftingInventory = inventory as CraftingInventory
        val itemResult = craftingInventory.result
        itemResult ?: return

        val customItem = CustomItemsPlugin.getInstance().set.getItem(itemResult)
        customItem ?: return

        val player = event.whoClicked as Player
        val block = player.getTargetBlock(null, 5)

        if (event.isShiftClick) {
            player.sendMessage("${ChatColor.RED}Musisz tworzyć przedmioty pojedynczo!")
            event.isCancelled = true

            return
        }

        //FABLED KINGDOMS VARIABLES
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null) {
            player.sendMessage("${ChatColor.RED}Nie mozesz korzystac ze stolu rzemieslniczego innego krolestwa!")
            event.isCancelled = true
            return
        }

        val result = UsefulMethods.getCraftingFromLocation(block.location)
        if (result == null || !result.next()) {
            player.sendMessage("To tylko zwykły stół")
            event.isCancelled = true

            return
        }

        val uuidOfCraftingTableOwner = result.getString("kingdom_id")
        if (uuidOfCraftingTableOwner != kingdom.kingdomUuid.toString()) {
            player.sendMessage("${ChatColor.RED}Nie mozesz korzystac ze stolu rzemieslniczego innego krolestwa!")
            event.isCancelled = true

            return
        }

        val recipeSet = result.getString("recipe_set")
        var itemType = customItem.name

        var ifItemExists = false
        val materials = Mines.access.config.getStringList("Recipes.$recipeSet")
        for (material in materials) {
            if (itemType == material) {
                ifItemExists = true
                break
            }
        }

        if (!ifItemExists) {
            player.sendMessage("${ChatColor.RED}W podanym stole rzemieślniczym nie możesz produkować danej rzeczy!")
            event.isCancelled = true

            return
        }

        val playersWithCooldown = Mines.access.playersWithCooldown

        val now = LocalDateTime.now()
        if (playersWithCooldown.contains(player.uniqueId)) {
            val cooldownTime = playersWithCooldown[player.uniqueId]

            val seconds = Duration.between(now, cooldownTime).seconds
            if (now.isBefore(cooldownTime)) {
                player.sendMessage("${ChatColor.RED}Dopiero za ${ChatColor.GOLD}$seconds" +
                        "${ChatColor.RED} sekund będziesz mógł stworzyć przedmiot!")
                event.isCancelled = true

                return
            }

            else playersWithCooldown.remove(player.uniqueId)
        }

        val cooldown = Mines.access.config.getInt("Cooldown.$itemType").toLong()
        if (cooldown > 0) {
            val cooldownTime = now.plusSeconds(cooldown)

            playersWithCooldown[player.uniqueId] = cooldownTime
        }
    }
}