package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.github.rhanjie.mines.utilities.database.UpdateQuery
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldguard.WorldGuard
import com.songoda.kingdoms.events.KingdomCreateEvent
import com.songoda.kingdoms.events.KingdomDeleteEvent
import com.songoda.kingdoms.events.KingdomMemberLeaveEvent
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import java.util.*
import java.awt.SystemColor.info



class KingdomCreateListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onKingdomCreate(event: KingdomCreateEvent) {
        val kingdom = event.kingdom
        val kingdomUuid = kingdom.kingdomUuid.toString()

        val craftingDefaultLimit = Mines.access.config.getInt("Crafting.MaxAmountPerKingdom")

        UsefulMethods.modifyCraftingTableLimit(kingdomUuid, craftingDefaultLimit)

        Bukkit.getPlayer(kingdom.king)?.sendMessage(
            "${ChatColor.WHITE}Dostępna ilość wolnych miejsc na stoły rzemieślnicze " +
            "wynosi ${ChatColor.GOLD}$craftingDefaultLimit${ChatColor.WHITE}!")
    }
}