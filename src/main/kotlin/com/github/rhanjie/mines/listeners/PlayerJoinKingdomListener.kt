package com.github.rhanjie.mines.listeners

import com.songoda.kingdoms.events.KingdomMemberJoinEvent
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

//KingdomMemberJoinEvent
class PlayerJoinKingdomListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onDestroyBlock(event: KingdomMemberJoinEvent) {
        Bukkit.getLogger().info("${ChatColor.GREEN}            LISTENER AKTYWOWANY = PlayerJoinKingdomListener")
    }
}