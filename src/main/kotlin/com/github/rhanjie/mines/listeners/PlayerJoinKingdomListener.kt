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
class PlayerJoinKingdomListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onPlayerJoinKingdom(event: KingdomMemberJoinEvent) {
        val world = event.kingdom.home_loc.world
        val kingdom = event.kingdom

        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer

        val regionsManager = container.get(BukkitAdapter.adapt(world)) ?: return
        val regionName = "${kingdom.kingdomName}_mine_region"

        val mineRegion = regionsManager.getRegion(regionName)

        mineRegion ?: return

        val playerDomain = mineRegion.members
        val player = Bukkit.getPlayer(event.kp.uuid)

        player ?: return

        playerDomain.addPlayer(player.uniqueId)
        mineRegion.members = playerDomain

        Bukkit.getPlayer(kingdom.king)?.sendMessage("${ChatColor.GREEN}Nowy członek pomyślnie dodany do regionu kopalni!")
    }
}