package com.github.rhanjie.craftingSystem.commands

import com.github.rhanjie.craftingSystem.CraftingSystem
import com.github.rhanjie.craftingSystem.utilities.UsefulMethods
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.util.*

class PluginCommands : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.isEmpty())
            return this.helpCommand(sender)

        val mainArg = args[0].toLowerCase()
        if (mainArg == "reload")
            return this.reloadCommand(sender)

        if (!UsefulMethods.isPlayer(sender)) {
            sender.sendMessage("[CraftingSystem] Tylko gracz może używać komend tego pluginu")

            return false
        }

        val player = sender as Player

        when (mainArg) {
            "h", "help"         -> return this.helpCommand(player)
            "i", "info"         -> return this.infoCommand(player)
            "c", "add"          -> return this.addCrafting(player, args)
            "r", "remove"       -> return this.removeCrafting(player)
            "t", "tax"          -> return this.setCraftingTableTaxAmount(player, args)
            "l", "limit"        -> return this.setCraftingTableLimit(player, args)

            else -> sender.sendMessage("${ChatColor.RED}Nieznana komenda!")
        }

        return false
    }

    private fun helpCommand(sender: CommandSender): Boolean {
        val help = StringBuilder().apply {
            append("--- [LISTA KOMEND] ---\n")
            append("${ChatColor.GREEN}/crafting help\n")
            append("${ChatColor.GREEN}/crafting info\n")
            append("${ChatColor.GREEN}/crafting add\n")
            append("${ChatColor.GREEN}/crafting remove\n")

            if (sender !is Player || sender.hasPermission("CraftingSystem.SetTaxationCommand"))
                append("${ChatColor.GREEN}/crafting tax <kwota>\n")

            if (sender !is Player || sender.hasPermission("CraftingSystem.SetCraftingTableLimit"))
                append("/crafting limit <nazwa_wlascicielaa> <kwota>\n")

            if (sender !is Player || sender.hasPermission("CraftingSystem.Reload"))
                append("/crafting reload\n")
        }

        sender.sendMessage(help.toString())
        return true
    }

    /******************************************************************************************************************/
    private fun infoCommand(player: Player): Boolean {
        //DO NOT MODIFY THIS METHOD

        val help = StringBuilder().apply {
            append("${ChatColor.WHITE}------ ${ChatColor.GREEN}CraftingSystem ${CraftingSystem.version}" +
                    "(for minecraft ${ChatColor.GOLD}1.15.2${ChatColor.WHITE}) ------\n")
            append("${ChatColor.GOLD}Author: ${ChatColor.WHITE}Marcin 'RhAnjiE' Dyla\n")
            append("${ChatColor.GOLD}Github: ${ChatColor.WHITE}https://github.com/Rhanjie\n")
            append("${ChatColor.GOLD}Linkedin: ${ChatColor.WHITE}https://linkedin.com/in/rhanjie/\n")
        }

        player.sendMessage(help.toString())
        return true
    }

    /******************************************************************************************************************/
    private fun reloadCommand(sender: CommandSender): Boolean {
        if (!sender.hasPermission("CraftingSystem.Reload")) {
            sender.sendMessage("${ChatColor.RED}Nie masz uprawnień, aby używać tej komendy!")

            return false
        }

        CraftingSystem.access.reload()
        sender.sendMessage("${ChatColor.GOLD}[NoticeBoard] ${ChatColor.GREEN}Plugin został przeładowany!")

        return true
    }

    /******************************************************************************************************************/
    private fun addCrafting(player: Player, args: Array<out String>): Boolean {
        //TODO: Check if player has permission to place blocks on the area

        val otherArgs = args.drop(1)
        if (otherArgs.size != 1) {
            player.sendMessage("${ChatColor.RED}Stół rzemieślniczy musi mieć jeden zestaw recept!")

            return false
        }

        val recipeSet = otherArgs[0]
        val craftingTableCreateCost = CraftingSystem.access.config.getInt("Recipes.$recipeSet.CreateCost")

        //TODO: Get money from player using vault api

        val location = player.getTargetBlock(setOf(Material.AIR, Material.GRASS), 10).location
        location.y += 1

        val data = UsefulMethods.getCraftingFromLocation(location)
        if (data != null && data.next()) {
            player.sendMessage("${ChatColor.RED}Podane miejsce jest zajęte przez inny stół rzemieślniczy!")

            return false
        }

        val ownerId = player.uniqueId.toString()
        if (UsefulMethods.checkIfCraftingLimitNotExceeded(ownerId)) {
            player.sendMessage("${ChatColor.RED}Twoje królestwo ma już maksymalną ilość stołów rzemieślniczych!")

            return false
        }

        val materialsList = CraftingSystem.access.config.getStringList("Recipes.$recipeSet.Elements")
        if (materialsList.isEmpty()) {
            player.sendMessage("${ChatColor.RED}Nie znaleziono zestawu o nazwie ${ChatColor.WHITE}'$recipeSet'")

            return false
        }

        for (materialType in materialsList) {
            try { Material.valueOf(materialType.toUpperCase()) }
            catch (exception: IllegalArgumentException) {
                Bukkit.getLogger().warning("Nie znaleziono materialu o nazwie ${ChatColor.WHITE}$materialType")

                continue
            }
        }

        UsefulMethods.addNewCrafting(ownerId, location, recipeSet)

        location.block.type = Material.CRAFTING_TABLE
        //TODO: Take money from player account

        player.sendMessage("${ChatColor.GREEN}Stworzono stół rzemieślniczy!")
        player.sendMessage("Pobrano ${ChatColor.GOLD}$craftingTableCreateCost ${ChatColor.WHITE}punktów zasobów")
        return true
    }

    /******************************************************************************************************************/
    private fun removeCrafting(player: Player): Boolean {
        val location = player.getTargetBlock(setOf(Material.AIR, Material.GRASS), 10).location
        val data = UsefulMethods.getCraftingFromLocation(location)

        if (data == null || !data.next()) {
            player.sendMessage("${ChatColor.RED}Podany stół rzemieślniczy jest bezpański!")

            return false
        }

        val ownerUuid = UUID.fromString(data.getString("owner_id"))
        if (ownerUuid != player.uniqueId) {
            player.sendMessage("${ChatColor.RED}Podany stół rzemieślniczy należy do kogoś innego!")

            return false
        }

        val craftingTableRemoveCost = CraftingSystem.access.config.getInt("Crafting.DefaultRemoveCost")

        //TODO: Get money from player using vault api and take tax value

        val craftingId = data.getInt("id")
        UsefulMethods.removeCraftingInDatabase(craftingId)

        location.block.type = Material.AIR

        return true
    }

    private fun setCraftingTableTaxAmount(player: Player, args: Array<out String>): Boolean {
        if (!player.hasPermission("CraftingSystem.SetTaxationCommand")) {
            player.sendMessage("${ChatColor.RED}Nie masz uprawnień, aby używać tej komendy!")

            return false
        }

        if (args.size != 2) {
            player.sendMessage("${ChatColor.RED}Niepoprawne argumenty!")
            player.sendMessage("${ChatColor.RED}Użycie: \"${ChatColor.GOLD}/crafting tax <amount>")

            return false
        }

        val block = player.getTargetBlock(null, 10)

        if (block.type != Material.CRAFTING_TABLE) {
            player.sendMessage("${ChatColor.RED}Musisz wskazać na stół rzemieślniczy!")

            return false
        }

        val data = UsefulMethods.getCraftingFromLocation(block.location)
        if (data == null || !data.next()) {
            player.sendMessage("${ChatColor.RED}Podany stół rzemieślniczy nie należy do żadnego królestwa!")

            return false
        }

        val craftingId = data.getInt("id")
        val ownerUuid = data.getString("Kingdom_id")

        val taxAmount: Int
        try { taxAmount = args[1].toInt() }
        catch (exception: NumberFormatException) {
            player.sendMessage("${ChatColor.RED} Niepoprawna kwota podatku!")

            return false
        }

        if (taxAmount == 0 && UsefulMethods.checkIfAnyCraftingIsNotTaxable(ownerUuid)) {
            player.sendMessage("${ChatColor.RED}Królestwo ma już jeden stół rzemieślniczy zwolniony z podatku!")

            return false
        }

        UsefulMethods.modifyCraftingTableTaxAmount(craftingId, taxAmount)
        player.sendMessage("${ChatColor.GREEN}Zmodyfikowano podatek za ten stół rzemieślniczy!")

        return true
    }

    private fun setCraftingTableLimit(player: Player, args: Array<out String>): Boolean {
        if (!player.hasPermission("CraftingSystem.SetCraftingTableLimit")) {
            player.sendMessage("${ChatColor.RED}Nie masz uprawnień, aby używać tej komendy!")

            return false
        }

        if (args.size != 3) {
            player.sendMessage("${ChatColor.RED}Niepoprawne argumenty!")
            player.sendMessage("${ChatColor.RED}Użycie: \"${ChatColor.GOLD}/crafting limit <nazwa_wlasciciela> <wartosc>")

            return false
        }

        val ownerName = args[1]
        val owner = Bukkit.getPlayer(ownerName)
        if (owner == null) {
            player.sendMessage("${ChatColor.RED}Gracz o nicku $ownerName nie istnieje!")

            return false;
        }

        val ownerUuid = owner.uniqueId.toString()
        val craftingLimit: Int
        try { craftingLimit = args[2].toInt() }
        catch (exception: NumberFormatException) {
            player.sendMessage("${ChatColor.RED} Niepoprawna ilość stołów rzemieślniczych!")

            return false
        }

        UsefulMethods.modifyCraftingTableLimit(ownerUuid, craftingLimit)
        player.sendMessage("${ChatColor.GREEN} Pomyślnie zaaktualizowano limit stołów rzemieślniczych na gracza $ownerName")

        return false
    }
}