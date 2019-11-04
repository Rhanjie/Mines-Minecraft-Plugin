package com.github.rhanjie.mines.listeners

import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.domains.DefaultDomain
import com.songoda.kingdoms.events.KingdomMemberJoinEvent
import com.songoda.kingdoms.events.KingdomMemberLeaveEvent
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

//KingdomMemberJoinEvent
class PlayerLeaveKingdomListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onPlayerLeaveKingdom(event: KingdomMemberLeaveEvent) {
        Bukkit.getLogger().info("------------ GRACZ OPUSCIL KROLESTWO!! ------------")

        val player = Bukkit.getOfflinePlayer(event.kp.uuid).player
        player ?: return

        val world = player.world

        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer

        val regionsManager = container.get(BukkitAdapter.adapt(world)) ?: return
        val regionName = "${event.kingdomName}_mine_region"

        val mineRegion = regionsManager.getRegion(regionName)

        mineRegion ?: return

        val playerDomain = mineRegion.members

        playerDomain.removePlayer(player.uniqueId)
        mineRegion.members = playerDomain
    }
}