package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.github.rhanjie.mines.utilities.database.UpdateQuery
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldguard.WorldGuard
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

class KingdomDeleteListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onKingdomDelete(event: KingdomDeleteEvent) {
        val kingdom = event.kingdom
        val kingdomUuid = kingdom.kingdomUuid.toString()
        val world = BukkitAdapter.adapt(kingdom.home_loc.world)
        val unusedBlocksToRemove = Mines.access.blocksToRemove

        var data = UsefulMethods.getCraftingsFromKingdomUuid(kingdomUuid)

        val databaseManager = Mines.access.databaseManager
        val transaction = databaseManager.transaction()
        transaction.start()

        data ?: return
        while (data.next()) {
            val craftingId = data.getInt("id")

            val x = data.getInt("position_x").toDouble()
            val y = data.getInt("position_y").toDouble()
            val z = data.getInt("position_z").toDouble()

            val location = Location(kingdom.home_loc.world, x, y, z)
            if (!event.isAsynchronous) {
                location.block.type = Material.AIR
            }

            //TODO: Call command that change block
            else unusedBlocksToRemove.add(location)

            UsefulMethods.removeCraftingInDatabase(craftingId)
        }

        transaction.commit()

        val regionName = "${kingdom.kingdomUuid}_mine_region"
        data = UsefulMethods.getRegionDataByName(regionName)

        if (data != null && data.next()) {
            val x = data.getInt("center_point_x").toDouble()
            val y = data.getInt("center_point_y").toDouble()
            val z = data.getInt("center_point_z").toDouble()

            val location = Location(kingdom.home_loc.world, x, y, z)
            if (!event.isAsynchronous) {
                location.block.type = Material.AIR
            }

            //TODO: Call command that change block
            else unusedBlocksToRemove.add(location)
        }

        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer

        val regionsManager = container.get(world) ?: return
        regionsManager.removeRegion(regionName)
        UsefulMethods.removeMineFromDatabase(regionName)

        Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "km reset")
        Bukkit.getPlayer(kingdom.king)?.sendMessage("${ChatColor.GREEN}Pomyślnie usunięto wszystkie stoły rzemieślnicze i regiony!")
    }
}