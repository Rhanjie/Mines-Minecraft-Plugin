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
            append("${ChatColor.GREEN}/mines ac / create_crafting\n")
            append("${ChatColor.RED}/mines rc / remove_crafting\n")

        }

        sender.sendMessage(help.toString())
        return true
    }

    /*********************************************************/
    private fun infoCommand(sender: CommandSender): Boolean {
        //DO NOT MODIFY THIS METHOD

        val help = StringBuilder().apply {
            append("${ChatColor.GREEN}-------- Mines 1.0-SNAPSHOT --------\n")
            append("${ChatColor.GOLD}Author: ${ChatColor.WHITE}Marcin 'RhAnjiE' Dyla\n")
            append("${ChatColor.GOLD}Github: ${ChatColor.WHITE}https://github.com/Rhanjie\n")
            append("${ChatColor.GOLD}Linkedin: ${ChatColor.WHITE}https://linkedin.com/in/rhanjie/\n")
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

        val region = ProtectedCuboidRegion(regionName, firstPoint, secondPoint)
        regionsManager.addRegion(region)

        val regions = ArrayList<ProtectedRegion>(regionsManager.regions.values)
        val overlappingRegions = region.getIntersectingRegions(regions)

        //TODO: Check if is not any exist region here (need more tests)
        player.sendMessage("List of regions: ${regionsManager.size()}")
        player.sendMessage("List of overlappingRegions: ${overlappingRegions.size}")
        if (overlappingRegions.size > 1) {
            player.sendMessage("${ChatColor.RED}W pobliżu jest już zajęty region. Znajdź inne miejsce pod kopalnię!")

            regionsManager.removeRegion(regionName)
            return false
        }

        kingdom.resourcepoints -= mineCreateCost

        //TODO: Add city members to region as a method (not tested yet)
        val playerDomain = DefaultDomain()
        for (memberUuid in kingdom.membersList) {
            playerDomain.addPlayer(memberUuid)
        }

        region.members = playerDomain

        if (args.size > 1) {
            val biomeType = args[1]

            player.sendMessage("${ChatColor.GOLD} $biomeType")

            val biome: Biome = Biome.valueOf(biomeType.toUpperCase())
            world.setBiome(location.blockX, location.blockZ, biome)
        }

        location.y += 1
        location.block.type = BEDROCK

        UsefulMethods.addNewMine(regionName, kingdom.kingdomUuid.toString(), world.uid.toString(), firstPoint, secondPoint)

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
        //FABLED KINGDOMS VARIABLES
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.king != player.uniqueId) {
            player.sendMessage("${ChatColor.RED} Nie możesz utworzyc strefy rzemieslniczej nie będąc zarządcą królestwa!")

            return false
        }

        //TODO: Check if position is in the mine region

        val materialsMap = mutableMapOf<String, Int>()

        val otherArgs = args.drop(1)
        for (recipeName in otherArgs) {
            val section = Mines.access.config.getConfigurationSection("Recipes.$recipeName")

            if (section == null) {
                player.sendMessage("${ChatColor.RED}Nie znaleziono zestawu przepisów o nazwie ${ChatColor.WHITE}'$recipeName'")

                continue
            }

            val materialsList = section.getValues(false)
            for ((materialType, cooldown) in materialsList) {
                try {
                    Material.valueOf(materialType.toUpperCase())
                }

                catch (exception: IllegalArgumentException) {
                    player.sendMessage("[Debug] Nie znaleziono podanego materialu! ($materialType)")

                    continue
                }

                player.sendMessage("Debug: $recipeName: $materialType and $cooldown")
                materialsMap[materialType] = cooldown as Int
            }
        }

        val regionName = "${kingdom.kingdomName}_mine_region"

        val location = player.getTargetBlock(null, 10).location
        val blockVector3 = BlockVector3.at(location.blockX, location.blockY, location.blockZ)

        location.block.type = Material.CRAFTING_TABLE

        UsefulMethods.addNewCraftingWithMaterials(regionName, kingdom.kingdomUuid.toString(), blockVector3, materialsMap)
        return true
    }

    private fun removeCrafting(player: Player, args: Array<out String>): Boolean {
        //TODO: Not finished yet

        return true
    }
}