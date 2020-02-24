package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldedit.world.World
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.protection.managers.RegionManager
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion
import com.sk89q.worldguard.protection.regions.ProtectedRegion
import com.songoda.kingdoms.constants.land.SimpleChunkLocation
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import java.util.*


class DestroyBlockListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onDestroyBlock(event: BlockBreakEvent) {
        val block = event.block

        when (block.type) {
            Material.BEACON         -> this.checkIfBeaconIsMineHeart(event, block)
            Material.CRAFTING_TABLE -> this.checkIfCraftingTableIsRegistered(event, block)

            else -> this.checkIfBlockIsNotRegisteredArea(event, block)
        }
    }

    private fun checkIfBlockIsNotRegisteredArea(event: BlockBreakEvent, block: Block) {
        val player = event.player
        if (player.hasPermission("Mines.DestroyOnNeutralArea"))
            return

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

            event.player.sendMessage("${ChatColor.RED}Nie możesz niszczyć bloków na terenie neutralnym!")
            event.isCancelled = true

            return
        }
    }

    private fun checkIfBeaconIsMineHeart(event: BlockBreakEvent, block: Block) {
        val location = block.location

        val data = UsefulMethods.getMineFromBeaconLocation(location)
        if (data == null || !data.next())
            return

        val player = event.player
        player.sendMessage("${ChatColor.RED}Nie mozesz niszczyc serca kopalni!")
        player.sendMessage("${ChatColor.RED}Użyj ${ChatColor.WHITE}/km remove mine${ChatColor.RED}, aby usunąć.")

        event.isCancelled = true
    }

    private fun checkIfCraftingTableIsRegistered(event: BlockBreakEvent, block: Block) {
        val location = block.location

        val data = UsefulMethods.getCraftingFromLocation(location)
        if (data == null || !data.next())
            return

        val player = event.player
        player.sendMessage("${ChatColor.RED}Nie mozesz niszczyc zarejestrowanego stołu rzemieślniczego!")
        player.sendMessage("${ChatColor.RED}Użyj ${ChatColor.WHITE}/km remove crafting${ChatColor.RED}, aby usunąć.")

        event.isCancelled = true
    }
}