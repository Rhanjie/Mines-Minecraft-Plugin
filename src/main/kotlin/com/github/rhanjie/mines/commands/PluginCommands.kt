package com.github.rhanjie.mines.commands

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.github.rhanjie.mines.utilities.database.MineRegionsTableManager
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.domains.DefaultDomain
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion
import com.sk89q.worldguard.protection.regions.ProtectedRegion
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.ChatColor
import org.bukkit.Material.BEDROCK
import org.bukkit.block.Biome
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.util.*

class PluginCommands : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.size == 0)
            return helpCommand(sender)

        when (args[0].toLowerCase()) {
            "h", "help" -> return helpCommand(sender)
            "i", "info" -> return infoCommand(sender)
            "c", "create" -> return createCommand(sender, args)
            "r", "remove" -> return removeCommand(sender)
            "ac", "add_crafting" -> return false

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
        //DO NOT MODIFY THIS METHOD

        val help = StringBuilder().apply {
            append("${ChatColor.GREEN}Mines 1.0-SNAPSHOT\n")
            append("Author:   ${ChatColor.GOLD}Marcin 'RhAnjiE' Dyla\n")
            append("Github:   ${ChatColor.GOLD}https://github.com/Rhanjie")
            append("Linkedin: ${ChatColor.GOLD}https://linkedin.com/in/rhanjie/")
        }

        sender.sendMessage(help.toString())
        return true
    }

    private fun createCommand(sender: CommandSender, args: Array<out String>): Boolean {
        if (!UsefulMethods.isPlayer(sender))
            return false

        val player = sender as Player
        val world = player.world

        //FABLED KINGDOMS VARIABLES
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.king != player.uniqueId) {
            player.sendMessage("${ChatColor.RED} Nie możesz założyć kopalni nie będąc zarządcą królestwa!")

            return false
        }

        //WORLD GUARD VARIABLES
        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer

        val regionsManager = container.get(BukkitAdapter.adapt(world)) ?: return false
        val regionName = "${kingdom.kingdomName}_mine_region"

        if (regionsManager.hasRegion(regionName)) {
            player.sendMessage("${ChatColor.RED} Kopalnia krolestwa ${ChatColor.GOLD}${kingdom.kingdomName} ${ChatColor.RED}istnieje!")

            return false
        }

        val location = player.getTargetBlock(null, 10).location
        val firstPoint = BlockVector3.at(location.blockX - 50, 0, location.blockZ - 50)
        val secondPoint = BlockVector3.at(location.blockX + 50, world.maxHeight, location.blockZ + 50)

        player.sendMessage("List of regionsManager: ${regionsManager.size()}")
        //TODO: Check if is not any exist region here
        /*if (!UsefulMethods.checkIfAreaHasNoRegions(regionsManager, firstPoint, secondPoint)) {
            player.sendMessage("${ChatColor.RED}W pobliżu jest już zajęty region. Znajdź inne miejsce pod kopalnię!")

            return false
        }*/

        val region = ProtectedCuboidRegion(regionName, firstPoint, secondPoint)
        regionsManager.addRegion(region)

        val regions = ArrayList<ProtectedRegion>(regionsManager.regions.values)
        val overlappingRegions = region.getIntersectingRegions(regions)

        //TODO: Check if is not any exist region here (not tested yet)
        if (overlappingRegions.size > 0) {
            player.sendMessage("${ChatColor.RED}W pobliżu jest już zajęty region. Znajdź inne miejsce pod kopalnię!")

            return false
        }

        //TODO: Add city members to region as a method (not tested yet)
        val playerDomain: DefaultDomain = DefaultDomain()
        for (memberUuid in kingdom.membersList) {
            playerDomain.addPlayer(memberUuid)
        }

        region.members = playerDomain

        if (args.size > 1) {
            val biomeType = args[1]

            player.sendMessage("${ChatColor.GOLD} $biomeType")

            val biome: Biome = Biome.valueOf(biomeType)
            world.setBiome(location.blockX, location.blockZ, biome)
        }

        location.y += 1
        location.block.type = BEDROCK

        val databaseManager = Mines.access.databaseManager
        val preparedStatement = databaseManager.updateQuery().setQuery(
            "INSERT INTO mine_regions (region_name, kingdom_id, world_uuid, " +
            "first_point_x, first_point_y. first_point_z, " +
            "second_point_x, second_point_y, second_point_z, created_at) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, now()) " +
            "ON DUPLICATE KEY UPDATE region_name = region_name;")

        if (preparedStatement == null) {
            player.sendMessage("Cos sie popsulo. Zglos to adminowi")

            return false
        }

        preparedStatement.setString(1, regionName)
        preparedStatement.setString(2, kingdom.kingdomUuid.toString())
        preparedStatement.setString(3, world.uid.toString())
        preparedStatement.setInt(4, firstPoint.x)
        preparedStatement.setInt(5, firstPoint.y)
        preparedStatement.setInt(6, firstPoint.z)
        preparedStatement.setInt(7, secondPoint.x)
        preparedStatement.setInt(8, secondPoint.y)
        preparedStatement.setInt(9, secondPoint.z)

        preparedStatement.execute()

        player.sendMessage("${ChatColor.GREEN} Stworzono kopalnie krolestwa ${ChatColor.GOLD}${kingdom.kingdomName}!")
        return true
    }

    //TODO: Not finished yet
    private fun removeCommand(sender: CommandSender): Boolean {
        if (!UsefulMethods.isPlayer(sender))
            return false

        val player = sender as Player
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.king != player.uniqueId) {
            player.sendMessage("${ChatColor.RED} Nie możesz założyć kopalni nie będąc zarządcą królestwa!")

            return false
        }

        val regionName = "${kingdom.kingdomName}_mine_region"

        //TODO: Check if mine region is exist and get center position to remove block

        val minesListTable = MineRegionsTableManager()
        //val regionData = minesListTable.getMineRegion(regionName)

        //if (regionData)

        //minesListTable.removeRegion(regionName)

        player.sendMessage("${ChatColor.GREEN} Usunieto kopalnie krolestwa ${ChatColor.GOLD}${kingdom.kingdomName}!")
        return true
    }

    private fun addCrafting(sender: CommandSender, args: Array<out String>): Boolean {


        return true
    }
}