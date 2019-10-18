package com.github.rhanjie.mines.commands

import com.github.rhanjie.mines.utilities.MineRegionsTableManager
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldedit.regions.CuboidRegion
import com.sk89q.worldedit.regions.Region
import com.sk89q.worldedit.world.World
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion
import com.sk89q.worldguard.protection.regions.ProtectedRegion
import com.sk89q.worldguard.protection.regions.RegionContainer
import com.songoda.kingdoms.Kingdoms
import com.songoda.kingdoms.manager.managers.PlayerManager
import com.songoda.kingdoms.objects.kingdom.Kingdom
import org.bukkit.ChatColor
import org.bukkit.Effect
import org.bukkit.Material
import org.bukkit.Material.*
import org.bukkit.block.Biome
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.lang.StringBuilder

class PluginCommands : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.size == 0)
            return helpCommand(sender)

        when (args[0].toLowerCase()) {
            "h", "help" -> return helpCommand(sender)
            "i", "info" -> return infoCommand(sender)
            "c", "create" -> return createCommand(sender, args)
            "r", "remove" -> return removeCommand(sender)
            "cc", "create_crafting" -> return false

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
            append("${ChatColor.GREEN}/mines c / create\n")
            append("${ChatColor.GREEN}/mines r / remove\n")
            append("${ChatColor.RED}/mines cc / create_crafting\n")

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

        val player: Player = sender
        val kingdomInstance = Kingdoms.getInstance()
        val playerManager = kingdomInstance.getManager(PlayerManager::class.java) as PlayerManager
        val kingdomPlayer = playerManager.getKingdomPlayer(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.owner == kingdomPlayer) {
            player.sendMessage("${ChatColor.RED} Nie możesz założyć kopalni nie będąc zarządcą królestwa!")

            return false
        }

        //TODO: Check if mine is exist
        //TODO: Check if is not any exist region here

        if (args.size == 1) {
            player.sendMessage("${ChatColor.RED} Musisz podać biom!")

            return false
        }

        val biomeType = args[1]

        player.sendMessage("${ChatColor.GOLD} $biomeType")

        val world = player.world
        val location = player.getTargetBlock(null, 10).location
        val biome: Biome = Biome.valueOf(biomeType)

        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer
        val regions = container.get(world as World) ?: return false

        //BukkitAdapter.adapt(world)

        val firstPoint = BlockVector3.at(location.blockX - 50, 0, location.blockZ - 50)
        val secondPoint = BlockVector3.at(location.blockX + 50, world.maxY, location.blockZ + 50)

        val regionName = "${kingdom.name}_mine_region"

        val region = ProtectedCuboidRegion(regionName, firstPoint, secondPoint)
        regions.addRegion(region)

        world.setBiome(location.blockX, location.blockZ, biome)

        val blockLocation = location
        blockLocation.y += 1
        blockLocation.block.type = BEDROCK

        world.playEffect(blockLocation, Effect.SMOKE, null, 5)

        val minesListTable = MineRegionsTableManager()
        minesListTable.addRegion(regionName, 0, firstPoint, secondPoint)

        player.sendMessage("${ChatColor.GREEN} Stworzono kopalnie krolestwa ${ChatColor.GOLD}${kingdom.name}!")
        return true
    }

    private fun removeCommand(sender: CommandSender): Boolean {
        if (sender !is Player) {
            sender.sendMessage("${ChatColor.RED} Tej komendy może używać tylko gracz!")

            return false
        }

        val player: Player = sender
        val kingdomInstance = Kingdoms.getInstance()
        val playerManager = kingdomInstance.getManager(PlayerManager::class.java) as PlayerManager
        val kingdomPlayer = playerManager.getKingdomPlayer(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.owner == kingdomPlayer) {
            player.sendMessage("${ChatColor.RED} Nie możesz usunąć kopalni nie będąc zarządcą królestwa!")

            return false
        }

        val regionName = "${kingdom.name}_mine_region"

        //TODO: Check if mine region is exist and get center position to remove block

        val minesListTable = MineRegionsTableManager()
        val regionData = minesListTable.getMineRegion(regionName)

        //if (regionData)

        minesListTable.removeRegion(regionName)

        player.sendMessage("${ChatColor.GREEN} Usunieto kopalnie krolestwa ${ChatColor.GOLD}${kingdom.name}!")
        return true
    }
}