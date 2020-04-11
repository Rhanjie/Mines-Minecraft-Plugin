package com.github.rhanjie.craftingSystem.listeners

import com.github.rhanjie.craftingSystem.CraftingSystem
import com.github.rhanjie.craftingSystem.utilities.UsefulMethods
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

        //TODO: Check if player has permission to using blocks on the area

        val result = UsefulMethods.getCraftingFromLocation(block.location)
        if (result == null || !result.next()) {
            player.sendMessage("Ten stół jest zaniedbany i bezpański...")
            event.isCancelled = true

            return
        }

        val recipeSet = result.getString("recipe_set")
        val itemType = customItem.name

        var ifItemExists = false
        val materials = CraftingSystem.access.config.getStringList("Recipes.$recipeSet.Elements")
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

        val playersWithCooldown = CraftingSystem.access.playersWithCooldown

        val now = LocalDateTime.now()
        if (playersWithCooldown.contains(player.uniqueId)) {
            val cooldownTime = playersWithCooldown[player.uniqueId]

            val seconds = Duration.between(now, cooldownTime).seconds
            if (now.isBefore(cooldownTime)) {
                player.sendMessage("${ChatColor.RED}Dopiero za ${ChatColor.GOLD}$seconds" +
                        "${ChatColor.RED} sekund będziesz mógł stworzyć kolejny przedmiot!")
                event.isCancelled = true

                return
            }

            else playersWithCooldown.remove(player.uniqueId)
        }

        val cooldown = CraftingSystem.access.config.getInt("Cooldown.$itemType").toLong()
        if (cooldown > 0) {
            val cooldownTime = now.plusSeconds(cooldown)

            playersWithCooldown[player.uniqueId] = cooldownTime
        }
    }
}