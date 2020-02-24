package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.utilities.UsefulMethods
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
import java.util.*

//KingdomMemberJoinEvent
class PlayerLeaveKingdomListener: Listener {
    @EventHandler(priority = EventPriority.HIGHEST)
    public fun onPlayerLeaveKingdom(event: KingdomMemberLeaveEvent) {
        val kingdom = UsefulMethods.getKingdomFromName(event.kingdomName)
        kingdom ?: return

        Bukkit.getLogger().info(kingdom.kingdomName + " vs " + event.kingdomName)

        val kindomId = kingdom.kingdomUuid.toString()
        val data = UsefulMethods.getMineRegionByKingdomId(kindomId)
        if (data == null || !data.next()) {
            return
        }

        val regionName = data.getString("region_name")
        val worldUuid = data.getString("world_uuid")
        val world = Bukkit.getWorld(UUID.fromString(worldUuid))

        val player = Bukkit.getOfflinePlayer(event.kp.uuid).player
        player ?: return

        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer

        val regionsManager = container.get(BukkitAdapter.adapt(world)) ?: return
        val mineRegion = regionsManager.getRegion(regionName)

        mineRegion ?: return

        val playerDomain = mineRegion.members

        playerDomain.removePlayer(player.uniqueId)
        mineRegion.members = playerDomain

        regionsManager.save()

        val king = Bukkit.getPlayer(kingdom.king)
        king?.sendMessage("${ChatColor.GREEN}Wydalony członek został pomyślnie usunięty z regionu!")
    }
}