package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.songoda.kingdoms.manager.game.GameManagement
import nl.knokko.customitems.plugin.CustomItemsPlugin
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
import org.bukkit.event.inventory.PrepareItemCraftEvent
import org.bukkit.inventory.ItemStack
import java.time.Duration
import java.time.LocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.toKotlinDuration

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
        var block = player.getTargetBlock(null, 5)

        val playersWithOpenedCrafting = Mines.access.playersWithOpenedCrafting
        if (playersWithOpenedCrafting.containsKey(player.uniqueId)) {
            val location = playersWithOpenedCrafting[player.uniqueId]!!

            block = location.block
        }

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
        var itemType = (event.currentItem as ItemStack).type.toString()
        val customItem = CustomItemsPlugin.getInstance().set.getItem(event.currentItem)

        if (customItem != null) {
            itemType = customItem.name
        }

        var ifItemExists = false
        val materials = Mines.access.config.getStringList("Recipes.$recipeSet.Elements")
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