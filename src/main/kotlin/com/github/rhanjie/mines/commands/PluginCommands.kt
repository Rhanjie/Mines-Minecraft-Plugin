package com.github.rhanjie.mines.commands

import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldedit.regions.CuboidRegion
import com.sk89q.worldedit.regions.Region
import com.sk89q.worldedit.world.World
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion
import com.sk89q.worldguard.protection.regions.ProtectedRegion
import com.sk89q.worldguard.protection.regions.RegionContainer
import org.bukkit.ChatColor
import org.bukkit.block.Biome
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.lang.StringBuilder

class PluginCommands : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        sender.sendMessage("test")

        if (args.size == 0)
            return helpCommand(sender)

        when (args[0].toLowerCase()) {
            "h", "help" -> return helpCommand(sender)
            "i", "info" -> return infoCommand(sender)
            "c", "create" -> return createCommand(sender, args)
            //...

            else -> sender.sendMessage("${ChatColor.RED}Nieznana komenda!")
        }


        return false
    }

    private fun helpCommand(sender: CommandSender): Boolean {
        val help = StringBuilder().apply {
            append("--- [LISTA KOMEND] ---\n")
            append("${ChatColor.GREEN}/mines help\n")
            append("${ChatColor.GREEN}/mines info\n")
            append("${ChatColor.GREEN}/mines create\n")
        }

        sender.sendMessage(help.toString())
        return true
    }

    private fun infoCommand(sender: CommandSender): Boolean {
        val help = StringBuilder().apply {
            append("${ChatColor.GREEN}Mines 1.0-SNAPSHOT\n")
            append("Author: ${ChatColor.GOLD}Marcin 'RhAnjiE' Dyla\n")
        }

        sender.sendMessage(help.toString())
        return true
    }

    private fun createCommand(sender: CommandSender, args: Array<out String>): Boolean {
        if (sender !is Player) {
            sender.sendMessage("${ChatColor.RED} Tej komendy może używać tylko gracz!")

            return false
        }

        if (args.size == 1) {
            sender.sendMessage("${ChatColor.RED} Musisz podać biom!")

            return false
        }

        val player: Player = sender
        val biomeType = args[1]

        player.sendMessage("${ChatColor.GOLD} $biomeType")

        val world = player.world
        val location = player.location.block.location
        val biome = Biome.valueOf(biomeType)

        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer
        val regions = container.get(world as World) ?: return false

        //BukkitAdapter.adapt(world)

        val firstPoint = BlockVector3.at(location.blockX - 50, 0, location.blockZ - 50)
        val secondPoint = BlockVector3.at(location.blockX + 50, 255, location.blockZ + 50)

        val region = ProtectedCuboidRegion("mines_region", firstPoint, secondPoint)
        regions.addRegion(region)

        world.setBiome(location.blockX, location.blockZ, biome)

        player.sendMessage("${ChatColor.GREEN} Stworzono nowy region!")
        return true
    }
}