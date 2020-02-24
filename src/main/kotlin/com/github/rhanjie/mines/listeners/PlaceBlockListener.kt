package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.Mines
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldedit.world.World
import com.sk89q.worldguard.WorldGuard
import com.songoda.kingdoms.constants.land.SimpleChunkLocation
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.ChatColor
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockPlaceEvent

class PlaceBlockListener : Listener{
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onBuildBlock(event: BlockPlaceEvent) {
        val player = event.player
        if (player.hasPermission("Mines.BuildOnNeutralArea"))
            return

        val block = event.block
        val location = block.location

        val landManager = GameManagement.getLandManager()
        val chunk = SimpleChunkLocation(location.chunk)
        val land = landManager.getOrLoadLand(chunk)

        //WORLD GUARD VARIABLES
        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer

        val worldEditWorld: World = BukkitAdapter.adapt(location.world)
        val regionManager = container.get(worldEditWorld) ?: return

        val point = BlockVector3.at(location.blockX, location.blockY, location.blockZ)
        val regions = regionManager.getApplicableRegions(point).regions

        if (land.ownerUUID == null && (regions == null || regions.size == 0)) {
            val ignoredBlocks = Mines.access.ignoredBlocks

            val size = ignoredBlocks.filter { it ==  block.type.toString()}.size
            if (size > 0)
                return

            event.player.sendMessage("${ChatColor.RED}Nie możesz budować na terenie neutralnym!")
            event.isCancelled = true

            return
        }
    }
}