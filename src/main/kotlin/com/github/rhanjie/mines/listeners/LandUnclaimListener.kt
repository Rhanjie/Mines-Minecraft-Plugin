package com.github.rhanjie.mines.listeners

import com.github.rhanjie.mines.utilities.UsefulMethods
import com.songoda.kingdoms.constants.land.SimpleChunkLocation
import com.songoda.kingdoms.events.LandUnclaimEvent
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Location
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

class LandUnclaimListener: Listener {
    @EventHandler(priority = EventPriority.HIGHEST)
    public fun onLandUnclaim(event: LandUnclaimEvent) {
        val kingdom = event.unclaimingKingdom
        val kingdomUuid = kingdom.kingdomUuid.toString()

        val location = event.land.loc
        val chunk = location.toChunk()
        val world = chunk.world

        val data = UsefulMethods.getCraftingsFromKingdomUuid(kingdomUuid)
        data ?: return

        var x: Double
        var y: Double
        var z: Double
        var craftingTableLocation: Location

        while (data.next()) {
            x = data.getInt("position_x").toDouble()
            y = data.getInt("position_y").toDouble()
            z = data.getInt("position_z").toDouble()

            craftingTableLocation = Location(world, x, y, z)

            if (chunk == craftingTableLocation.chunk) {
                val player = Bukkit.getPlayer(kingdom.king)
                player?.sendMessage("${ChatColor.RED}Nie możesz porzucić terytorium, na którym masz zarejestrowane strefy rzemieślnicze!")

                GameManagement.getLandManager().claimLand(location, kingdom)
                event.isCancelled = true
                return
            }
        }
    }
}