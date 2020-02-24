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
import org.bukkit.World
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import java.util.*

class PlayerJoinKingdomListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onPlayerJoinKingdom(event: KingdomMemberJoinEvent) {
        val kingdom = event.kingdom
        val world: World?

        val kingdomId = kingdom.kingdomUuid.toString()
        val data = UsefulMethods.getMineRegionByKingdomId(kingdomId)
        if (data == null || !data.next()) {
            return
        }

        val regionName = data.getString("region_name")

        world = if (event.kingdom.home_loc == null) {
            Bukkit.getLogger().warning("Królestwo nie posiada lokalizacji!")

            val worldUuid = data.getString("world_uuid")
            Bukkit.getWorld(UUID.fromString(worldUuid))
        }

        else event.kingdom.home_loc.world

        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer

        val regionsManager = container.get(BukkitAdapter.adapt(world)) ?: return
        val mineRegion = regionsManager.getRegion(regionName)

        mineRegion ?: return

        val playerDomain = mineRegion.members
        val player = Bukkit.getPlayer(event.kp.uuid)

        player ?: return

        playerDomain.addPlayer(player.uniqueId)
        mineRegion.members = playerDomain

        regionsManager.save()

        Bukkit.getPlayer(kingdom.king)?.sendMessage("${ChatColor.GREEN}Nowy członek pomyślnie dodany do regionu kopalni!")
    }
}