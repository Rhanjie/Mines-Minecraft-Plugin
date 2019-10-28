package com.github.rhanjie.mines.commands

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.domains.DefaultDomain
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion
import com.sk89q.worldguard.protection.regions.ProtectedRegion
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.Material.BEDROCK
import org.bukkit.block.Biome
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.util.*
import org.bukkit.configuration.ConfigurationSection



class PluginCommands : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.size == 0)
            return helpCommand(sender)

        if (!UsefulMethods.isPlayer(sender))
            return false

        val player = sender as Player

        when (args[0].toLowerCase()) {
            "h", "help"             -> return helpCommand(player)
            "i", "info"             -> return infoCommand(player)
            "c", "create"           -> return createCommand(player, args)
            "r", "remove"           -> return removeCommand(player)
            "ac", "add_crafting"    -> return addCrafting(player, args)
            "rc", "remove_crafting" -> return removeCrafting(player, args)

            //...

            else -> sender.sendMessage("${ChatColor.RED}Nieznana komenda!")
        }

        return false
    }

    /*********************************************************/
    private fun helpCommand(sender: CommandSender): Boolean {
        val help = StringBuilder().apply {
            append("--- [LISTA KOMEND] ---\n")
            append("${ChatColor.GREEN}/mines help\n")
            append("${ChatColor.GREEN}/mines info\n")
            append("${ChatColor.GREEN}/mines c / create\n")
            append("${ChatColor.GREEN}/mines r / remove\n")
            append("${ChatColor.RED}/mines cc / create_crafting\n")
            append("${ChatColor.RED}/mines rc / remove_crafting\n")

        }

        sender.sendMessage(help.toString())
        return true
    }

    /*********************************************************/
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

    /*********************************************************/
    private fun createCommand(player: Player, args: Array<out String>): Boolean {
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

        val mineCreateCost = Mines.access.config.getInt("Mine.CreateCost")
        if (kingdom.resourcepoints < mineCreateCost) {
            player.sendMessage("${ChatColor.RED}Zbyt mało funduszy na założenie kopalni!!")

            return false
        }

        kingdom.resourcepoints -= mineCreateCost

        val region = ProtectedCuboidRegion(regionName, firstPoint, secondPoint)
        regionsManager.addRegion(region)

        val regions = ArrayList<ProtectedRegion>(regionsManager.regions.values)
        val overlappingRegions = region.getIntersectingRegions(regions)

        //TODO: Check if is not any exist region here (not tested yet)
        player.sendMessage("List of regions: ${regionsManager.size()}")
        player.sendMessage("List of overlappingRegions: ${overlappingRegions.size}")
        if (overlappingRegions.size > 0) {
            player.sendMessage("${ChatColor.RED}W pobliżu jest już zajęty region. Znajdź inne miejsce pod kopalnię!")

            regionsManager.removeRegion(regionName)
            return false
        }

        //TODO: Add city members to region as a method (not tested yet)
        val playerDomain = DefaultDomain()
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

    /*********************************************************/
    //TODO: Not tested yet
    private fun removeCommand(player: Player): Boolean {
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

        if (!regionsManager.hasRegion(regionName)) {
            player.sendMessage("${ChatColor.RED} Kopalnia krolestwa ${ChatColor.GOLD}${kingdom.kingdomName} ${ChatColor.RED} nie istnieje!")

            return false
        }

        //TODO: Add protection against accidental deletion
        regionsManager.removeRegion(regionName)

        //TODO: Remove from database (not tested yet)
        UsefulMethods.removeMineFromDatabase(regionName)

        //TODO: Remove block

        player.sendMessage("${ChatColor.GREEN} Usunieto kopalnie krolestwa ${ChatColor.GOLD}${kingdom.kingdomName}!")
        return true
    }

    /*********************************************************/
    private fun addCrafting(player: Player, args: Array<out String>): Boolean {
        val world = player.world

        //FABLED KINGDOMS VARIABLES
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.king != player.uniqueId) {
            player.sendMessage("${ChatColor.RED} Nie możesz utworzyc strefy rzemieslniczej nie będąc zarządcą królestwa!")

            return false
        }

        //TODO: Check if position is in the mine region

        for (recipeName in args) {
            val section = Mines.access.config.getConfigurationSection("Recipes.$recipeName")

            if (section == null) {
                player.sendMessage("${ChatColor.RED}Nie znaleziono zestawu przepisów o nazwie ${ChatColor.WHITE}'$recipeName'")

                continue
            }

            val materialsList = section.getValues(false)
            for ((materialType, cooldown) in materialsList) {
                val material = Material.valueOf(materialType as String)

                player.sendMessage("Debug: $recipeName: $materialType and $cooldown")

                //TODO: Register materials in database
            }
        }

        return true
    }

    private fun removeCrafting(player: Player, args: Array<out String>): Boolean {
        return true
    }
}