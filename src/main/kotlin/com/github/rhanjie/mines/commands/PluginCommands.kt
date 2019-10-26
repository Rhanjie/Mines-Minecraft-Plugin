package com.github.rhanjie.mines.commands

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.database.MineRegionsTableManager
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldedit.world.World
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion
import com.songoda.kingdoms.main.Kingdoms
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.ChatColor
import org.bukkit.Effect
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
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        //if (kingdom == null || !kingdomPlayer.rank.isHigherOrEqualTo(kingdom.permissionsInfo.sethome)) {
        if (kingdom == null || kingdom.king != player.uniqueId) {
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
        //TODO: Cannot be cast

        val regions = container.get(BukkitAdapter.adapt(world)) ?: return false

        //BukkitAdapter.adapt(world)

        val firstPoint = BlockVector3.at(location.blockX - 50, 0, location.blockZ - 50)
        val secondPoint = BlockVector3.at(location.blockX + 50, world.maxHeight, location.blockZ + 50)

        val regionName = "${kingdom.kingdomName}_mine_region"

        val region = ProtectedCuboidRegion(regionName, firstPoint, secondPoint)
        regions.addRegion(region)

        world.setBiome(location.blockX, location.blockZ, biome)

        val blockLocation = location
        blockLocation.y += 1
        blockLocation.block.type = BEDROCK

        //world.playEffect(blockLocation, Effect.SMOKE, null, 5)
        world.strikeLightning(blockLocation)

        val minesListTable = MineRegionsTableManager()
        //minesListTable.addRegion(regionName, 0, firstPoint, secondPoint)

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
        //TODO: Get kingdom id
        preparedStatement.setString(2, world.uid.toString())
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

    private fun removeCommand(sender: CommandSender): Boolean {
        if (sender !is Player) {
            sender.sendMessage("${ChatColor.RED} Tej komendy może używać tylko gracz!")

            return false
        }

        val player: Player = sender
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        //if (kingdom == null || !kingdomPlayer.rank.isHigherOrEqualTo(kingdom.permissionsInfo.sethome)) {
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
}