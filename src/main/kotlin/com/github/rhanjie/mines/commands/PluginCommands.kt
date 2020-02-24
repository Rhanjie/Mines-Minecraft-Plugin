package com.github.rhanjie.mines.commands

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.UsefulMethods
import com.sk89q.worldedit.EditSession
import com.sk89q.worldedit.WorldEdit
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard
import com.sk89q.worldedit.function.biome.BiomeReplace
import com.sk89q.worldedit.function.operation.Operations
import com.sk89q.worldedit.function.visitor.FlatRegionVisitor
import com.sk89q.worldedit.math.BlockVector2
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldedit.regions.CuboidRegion
import com.sk89q.worldedit.regions.Region
import com.sk89q.worldedit.regions.Regions
import com.sk89q.worldedit.regions.selector.CuboidRegionSelector
import com.sk89q.worldedit.world.World
import com.sk89q.worldedit.world.biome.BiomeType
import com.sk89q.worldguard.LocalPlayer
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion
import com.sk89q.worldguard.protection.regions.ProtectedRegion
import com.songoda.kingdoms.constants.land.SimpleChunkLocation
import com.songoda.kingdoms.manager.game.GameManagement
import com.songoda.kingdoms.manager.game.LandManager
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.Material.BEACON
import org.bukkit.block.Biome
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import java.util.*


class PluginCommands : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.isEmpty())
            return this.helpCommand(sender)

        val mainArg = args[0].toLowerCase()
        if (mainArg == "clear")
            return this.clearUnusedBlocksCommand(sender)

        if (mainArg == "reload")
            return this.reloadCommand(sender)

        if (!UsefulMethods.isPlayer(sender)) {
            sender.sendMessage("[Mines] Tylko gracz może używać komend tego pluginu")

            return false
        }

        val player = sender as Player

        when (mainArg) {
            "h", "help"         -> return this.helpCommand(player)
            "i", "info"         -> return this.infoCommand(player)
            "c", "add"          -> return this.createSubCommand(player, args)
            "r", "remove"       -> return this.removeSubCommand(player, args)
            "rr", "reset"       -> return this.resetCommand(player)
            "t", "tax"          -> return this.setCraftingTableTaxAmount(player, args)
            "l", "limit"        -> return this.setCraftingTableLimit(player, args)

            else -> sender.sendMessage("${ChatColor.RED}Nieznana komenda!")
        }

        return false
    }

    private fun createSubCommand(player: Player, args: Array<out String>): Boolean {
        val otherArgs = args.drop(1)

        if (otherArgs.isEmpty()) {
            player.sendMessage("${ChatColor.RED}Brakuje obiektu, który ma zostać stworzony!")
            player.sendMessage("Dostępne opcje: ${ChatColor.GOLD}mine , crafting <zestawy_receptur>")

            return false
        }

        when(otherArgs[0].toLowerCase()) {
            "m", "mine"      -> return createCommand(player, otherArgs.toTypedArray())
            "c", "crafting"  -> return addCrafting(player, otherArgs.toTypedArray())

            else -> {
                player.sendMessage("${ChatColor.RED}Nieznany obiekt do stworzenia!")
                player.sendMessage("Dostępne opcje: ${ChatColor.GOLD}mine , crafting <zestawy_receptur>")
            }
        }

        return false
    }

    private fun removeSubCommand(player: Player, args: Array<out String>): Boolean {
        val otherArgs = args.drop(1)

        if (otherArgs.isEmpty()) {
            player.sendMessage("${ChatColor.RED}Brakuje obiektu, który ma zostać usunięty!")
            player.sendMessage("Dostępne opcje: ${ChatColor.GOLD}mine , crafting")

            return false
        }

        when(otherArgs[0].toLowerCase()) {
            "m", "mine"      -> return removeCommand(player)
            "c", "crafting"  -> return removeCrafting(player)

            else -> {
                player.sendMessage("${ChatColor.RED}Nieznany obiekt do usunięcia!")
                player.sendMessage("Dostępne opcje: ${ChatColor.GOLD}mine , crafting")
            }
        }

        return false
    }

    /******************************************************************************************************************/
    private fun helpCommand(sender: CommandSender): Boolean {
        val help = StringBuilder().apply {
            append("--- [LISTA KOMEND] ---\n")
            append("${ChatColor.GREEN}/km help\n")
            append("${ChatColor.GREEN}/km info\n")
            append("${ChatColor.GREEN}/km add <obiekt>\n")
            append("${ChatColor.GREEN}/km remove <obiekt>\n")
            append("${ChatColor.GREEN}/km reset\n")

            if (sender !is Player || sender.hasPermission("Mines.SetTaxationCommand"))
                append("${ChatColor.GREEN}/km tax <kwota>\n")

            if (sender !is Player || sender.hasPermission("Mines.SetCraftingTableLimit"))
                append("/km limit <nazwa_królestwa> <kwota>\n")

            if (sender !is Player || sender.hasPermission("Mines.Reload"))
                append("/km reload\n")
        }

        sender.sendMessage(help.toString())
        return true
    }

    /******************************************************************************************************************/
    private fun infoCommand(player: Player): Boolean {
        //DO NOT MODIFY THIS METHOD

        val help = StringBuilder().apply {
            append("${ChatColor.WHITE}------ ${ChatColor.GREEN}Mines ${Mines.version}" +
                    "(for minecraft ${ChatColor.GOLD}1.13.2${ChatColor.WHITE}) ------\n")
            append("${ChatColor.GOLD}Author: ${ChatColor.WHITE}Marcin 'RhAnjiE' Dyla\n")
            append("${ChatColor.GOLD}Github: ${ChatColor.WHITE}https://github.com/Rhanjie\n")
            append("${ChatColor.GOLD}Linkedin: ${ChatColor.WHITE}https://linkedin.com/in/rhanjie/\n")
        }

        player.sendMessage(help.toString())
        return true
    }

    /******************************************************************************************************************/
    private fun reloadCommand(sender: CommandSender): Boolean {
        if (!sender.hasPermission("Mines.Reload")) {
            sender.sendMessage("${ChatColor.RED}Nie masz uprawnień, aby używać tej komendy!")

            return false
        }

        Mines.access.reload()
        sender.sendMessage("${ChatColor.GOLD}[NoticeBoard] ${ChatColor.GREEN}Plugin został przeładowany!")

        return true
    }

    /******************************************************************************************************************/
    private fun createCommand(player: Player, args: Array<out String>): Boolean {
        val world = player.world

        //FABLED KINGDOMS VARIABLES
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.king != player.uniqueId) {
            player.sendMessage("${ChatColor.RED}Nie możesz założyć kopalni nie będąc zarządcą królestwa!")

            return false
        }

        if (kingdom.home_loc == null) {
            player.sendMessage("${ChatColor.RED}Królestwo nie ma ustalonej pozycji domowej!")
            player.sendMessage("${ChatColor.RED}Użyj ${ChatColor.WHITE}/k sethome ${ChatColor.RED}i spróbuj ponownie")

            return false
        }

        //WORLD GUARD VARIABLES
        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer

        val worldEditWorld: World = BukkitAdapter.adapt(world)
        val regionsManager = container.get(worldEditWorld) ?: return false

        val kingdomId = kingdom.kingdomUuid.toString()
        val mineRegionData = UsefulMethods.getMineRegionByKingdomId(kingdomId)
        if (mineRegionData != null && mineRegionData.next()) {
            player.sendMessage("${ChatColor.RED}Kopalnia krolestwa ${ChatColor.GOLD}${kingdom.kingdomName} ${ChatColor.RED}istnieje!")

            return false
        }

        val width = Mines.access.config.getInt("Mine.Width") / 2
        val height = Mines.access.config.getInt("Mine.Height") / 2

        val location = player.getTargetBlock(setOf(Material.AIR, Material.GRASS), 10).location
        val firstPoint = BlockVector3.at(location.blockX - width, 0, location.blockZ - height)
        val secondPoint = BlockVector3.at(location.blockX + width, world.maxHeight, location.blockZ + height)

        val mineCreateCost = Mines.access.config.getInt("Mine.CreateCost")
        if (kingdom.resourcepoints < mineCreateCost) {
            player.sendMessage("${ChatColor.RED}Zbyt mało funduszy na założenie kopalni! Potrzeba ${ChatColor.GOLD}$mineCreateCost")

            return false
        }

        /*var biome: Biome? = null
        if (args.size > 1) {
            val biomeType = args[1]

            try { biome = Biome.valueOf(biomeType.toUpperCase()) }
            catch (exception: IllegalArgumentException) {
                player.sendMessage("${ChatColor.RED}Nie znaleziono biomu o nazwie ${ChatColor.WHITE}$biomeType")

                return false
            }
        }*/

        val hintMessage = """
            ${ChatColor.GOLD}1${ChatColor.WHITE} - Metale
            ${ChatColor.GOLD}2${ChatColor.WHITE} - Błyskotki
            ${ChatColor.GOLD}3${ChatColor.WHITE} - Uniwersalne
        """.trimIndent()

        if (args.size != 2) {
            player.sendMessage("${ChatColor.RED}Musisz określić typ kopalni!")
            player.sendMessage(hintMessage)

            return false
        }

        var type = 0
        try {
            type = args[1].toInt()
        }

        catch (exception: NumberFormatException) {
            player.sendMessage("${ChatColor.RED}Zły typ kopalni!")
            player.sendMessage(hintMessage)

            return false
        }

        if (type < 1 || type > 3) {
            player.sendMessage("${ChatColor.RED}Zły typ kopalni!")
            player.sendMessage(hintMessage)

            return false
        }

        type -= 1

        val minDistance = Mines.access.config.getInt("Mine.MinDistance")
        val maxDistance = Mines.access.config.getInt("Mine.MaxDistance")

        if (location.distance(kingdom.home_loc) < minDistance) {
            player.sendMessage("${ChatColor.RED}Za mały dystans pomiędzy królestwem a kopalnią!")
            player.sendMessage("${ChatColor.RED}Dozwolona odległość od lokalizacji domowej to " +
                    "od ${ChatColor.GOLD}$minDistance ${ChatColor.RED}do ${ChatColor.GOLD}$maxDistance")

            return false
        }

        if (location.distance(kingdom.home_loc) > maxDistance) {
            player.sendMessage("${ChatColor.RED}Za duży dystans pomiędzy królestwem a kopalnią!")
            player.sendMessage("${ChatColor.RED}Dozwolona odległość od lokalizacji domowej to " +
                    "od ${ChatColor.GOLD}$minDistance ${ChatColor.RED}do ${ChatColor.GOLD}$maxDistance")

            return false
        }

        val landManager = GameManagement.getLandManager()
        val firstPointLocation = Location(world, firstPoint.x.toDouble(), firstPoint.y.toDouble(), firstPoint.z.toDouble())
        val secondPointLocation = Location(world, secondPoint.x.toDouble(), secondPoint.y.toDouble(), secondPoint.z.toDouble())
        val chunks = UsefulMethods.getAllChunksInArea(firstPointLocation, secondPointLocation)

        for (chunk in chunks) {
            val simpleChunk = SimpleChunkLocation(chunk)
            val land = landManager.getOrLoadLand(simpleChunk)

            if (land.ownerUUID != null) {
                player.sendMessage("${ChatColor.RED}Podane terytorium jest zajęte! Znajdź inne miejsce")

                return false
            }
        }

        val slots = Mines.access.config.getInt("Mine.AvailableRegionSlotsPerType")
        val prefix = Mines.access.config.getString("Mine.MineRegionPrefix")

        var foundUnusedRegionName = false
        var regionName = ""

        for (i in 0..slots) {
            if (regionsManager.hasRegion("$prefix${type}_$i"))
                continue

            regionName = "$prefix${type}_$i"
            foundUnusedRegionName = true
            break
        }

        if (!foundUnusedRegionName) {
            player.sendMessage("${ChatColor.RED}Nie znaleziono wolnej nazwy na utworzenie regionu! Zgłoś ten błąd administracji")

            return false
        }

        val region = ProtectedCuboidRegion(regionName, firstPoint, secondPoint)
        regionsManager.addRegion(region)

        val regions = ArrayList<ProtectedRegion>(regionsManager.regions.values)
        val overlappingRegions = region.getIntersectingRegions(regions)

        if (overlappingRegions.size > 1) {
            player.sendMessage("${ChatColor.RED}W pobliżu jest już zajęty region. Znajdź inne miejsce pod kopalnię!")

            regionsManager.removeRegion(regionName)
            return false
        }

        val playerDomain = region.members
        for (memberUuid in kingdom.membersList) {
            playerDomain.addPlayer(memberUuid)
        }

        region.members = playerDomain
        regionsManager.save()

        /*if (biome != null) {
            UsefulMethods.setBiomeOnArea(firstPointLocation, secondPointLocation, biome)
            player.sendMessage("${ChatColor.GREEN}W regionie kopalni został zmieniony biom! Zaloguj się ponownie")
        }*/

        location.y += 1
        location.block.type = BEACON

        val centerPoint = BlockVector3.at(location.blockX, location.blockY, location.blockZ)
        UsefulMethods.addNewMine(regionName, kingdom.kingdomUuid.toString(), world.uid.toString(), centerPoint)

        kingdom.resourcepoints -= mineCreateCost

        Bukkit.getScheduler().runTaskAsynchronously(Mines.access, Runnable {
            UsefulMethods.saveMapRegionToFile(regionName, firstPointLocation, secondPointLocation)
        })

        player.sendMessage("${ChatColor.GREEN}Stworzono kopalnie krolestwa ${ChatColor.GOLD}${kingdom.kingdomName}")
        player.sendMessage("Pobrano ${ChatColor.GOLD}$mineCreateCost ${ChatColor.WHITE}punktów zasobów")

        return true
    }

    /******************************************************************************************************************/
    private fun removeCommand(player: Player): Boolean {
        val world = player.world

        //FABLED KINGDOMS VARIABLES
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.king != player.uniqueId) {
            player.sendMessage("${ChatColor.RED}Nie możesz usunąć kopalni nie będąc zarządcą królestwa!")

            return false
        }

        //WORLD GUARD VARIABLES
        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer

        val regionsManager = container.get(BukkitAdapter.adapt(world)) ?: return false
        val location = player.getTargetBlock(setOf(Material.AIR, Material.GRASS), 10).location

        if(location.block.type != BEACON) {
            player.sendMessage("${ChatColor.RED}Musisz trzymac kursor na sercu kopalni!")

            return false
        }

        val data = UsefulMethods.getMineFromBeaconLocation(location)
        if (data == null || !data.next()) {
            player.sendMessage("${ChatColor.RED}Kopalnia krolestwa ${ChatColor.GOLD}${kingdom.kingdomName} ${ChatColor.RED} nie istnieje!")

            return false
        }

        val kingdomUuid = data.getString("kingdom_id")
        if (kingdomUuid != kingdom.kingdomUuid.toString()) {
            player.sendMessage("${ChatColor.RED}Podana kopalnia należy do innego królestwa!")

            return false
        }

        val mineRemoveCost = Mines.access.config.getInt("Mine.RemoveCost")
        if (kingdom.resourcepoints < mineRemoveCost) {
            player.sendMessage("${ChatColor.RED}Zbyt mało funduszy na usunięcie kopalni! Potrzeba ${ChatColor.GOLD}$mineRemoveCost")

            return false
        }

        val regionName = data.getString("region_name")

        location.block.type = Material.AIR
        UsefulMethods.removeMineFromDatabase(regionName)
        regionsManager.removeRegion(regionName)

        kingdom.resourcepoints -= mineRemoveCost

        player.sendMessage("${ChatColor.GREEN}Usunieto kopalnie krolestwa ${ChatColor.GOLD}${kingdom.kingdomName}!")
        player.sendMessage("Pobrano ${ChatColor.GOLD}$mineRemoveCost ${ChatColor.WHITE}punktów zasobów")
        return true
    }

    /******************************************************************************************************************/
    private fun addCrafting(player: Player, args: Array<out String>): Boolean {
        //FABLED KINGDOMS VARIABLES
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.king != player.uniqueId) {
            player.sendMessage("${ChatColor.RED} Nie możesz utworzyc strefy rzemieslniczej nie będąc zarządcą królestwa!")

            return false
        }

        if (kingdom.home_loc == null) {
            player.sendMessage("${ChatColor.RED}Królestwo nie ma ustalonej pozycji domowej!")
            player.sendMessage("${ChatColor.RED}Użyj ${ChatColor.WHITE}/k sethome ${ChatColor.RED}i spróbuj ponownie")

            return false
        }

        val otherArgs = args.drop(1)
        if (otherArgs.size != 1) {
            player.sendMessage("${ChatColor.RED}Stół rzemieślniczy musi mieć jeden zestaw recept!")

            return false
        }

        val recipeSet = otherArgs[0]
        val craftingTableCreateCost = Mines.access.config.getInt("Recipes.$recipeSet.CreateCost")

        if (kingdom.resourcepoints < craftingTableCreateCost) {
            player.sendMessage("${ChatColor.RED}Zbyt mało funduszy na założenie stołu rzemieślniczego! " +
                    "Potrzeba ${ChatColor.GOLD}$craftingTableCreateCost")

            return false
        }

        val location = player.getTargetBlock(setOf(Material.AIR, Material.GRASS), 10).location
        location.y += 1

        val landManager = GameManagement.getLandManager()
        val chunk = SimpleChunkLocation(location.chunk)
        val land = landManager.getOrLoadLand(chunk)
        if (land.ownerUUID != kingdom.kingdomUuid) {
            player.sendMessage("${ChatColor.RED}Stoły rzemieślnicze możesz kłaść tylko na swoim terytorium!")

            return false
        }

        val data = UsefulMethods.getCraftingFromLocation(location)
        if (data != null && data.next()) {
            player.sendMessage("${ChatColor.RED}Podane miejsce jest zajęte przez inny stół rzemieślniczy!")

            return false
        }

        val kingdomId = kingdom.kingdomUuid.toString()
        if (UsefulMethods.checkIfCraftingLimitNotExceeded(kingdomId)) {
            player.sendMessage("${ChatColor.RED}Twoje królestwo ma już maksymalną ilość stołów rzemieślniczych!")

            return false
        }


        val materialsList = Mines.access.config.getStringList("Recipes.$recipeSet.Elements")
        if (materialsList.isEmpty()) {
            player.sendMessage("${ChatColor.RED}Nie znaleziono zestawu o nazwie ${ChatColor.WHITE}'$recipeSet'")

            return false
        }

        for (materialType in materialsList) {
            try {
                Material.valueOf(materialType.toUpperCase())
            }

            catch (exception: IllegalArgumentException) {
                Bukkit.getLogger().warning("Nie znaleziono materialu o nazwie ${ChatColor.WHITE}$materialType")

                continue
            }
        }

        UsefulMethods.addNewCrafting(kingdom.kingdomUuid.toString(), location, recipeSet)

        location.block.type = Material.CRAFTING_TABLE
        kingdom.resourcepoints -= craftingTableCreateCost

        player.sendMessage("${ChatColor.GREEN}Stworzono stół rzemieślniczy królestwa ${ChatColor.GOLD}${kingdom.kingdomName}")
        player.sendMessage("Pobrano ${ChatColor.GOLD}$craftingTableCreateCost ${ChatColor.WHITE}punktów zasobów")
        return true
    }

    /******************************************************************************************************************/
    private fun removeCrafting(player: Player): Boolean {
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.king != player.uniqueId) {
            player.sendMessage("${ChatColor.RED}Nie możesz używać tej komendy nie będąc zarządcą królestwa!")

            return false
        }

        val location = player.getTargetBlock(setOf(Material.AIR, Material.GRASS), 10).location
        val data = UsefulMethods.getCraftingFromLocation(location)

        if (data == null || !data.next()) {
            player.sendMessage("${ChatColor.RED}Podany stół rzemieślniczy nie należy do żadnego królestwa!")

            return false
        }

        val kingdomUuid = UUID.fromString(data.getString("kingdom_id"))
        if (kingdom.kingdomUuid != kingdomUuid) {
            player.sendMessage("${ChatColor.RED}Podany stół rzemieślniczy należy do innego królestwa!")

            return false
        }

        val craftingTableRemoveCost = Mines.access.config.getInt("Crafting.DefaultRemoveCost")
        if (kingdom.resourcepoints < craftingTableRemoveCost) {
            player.sendMessage("${ChatColor.RED}Zbyt mało funduszy na usunięcie stołu rzemieślniczego! " +
                    "Potrzeba ${ChatColor.GOLD}$craftingTableRemoveCost")

            return false
        }

        val craftingId = data.getInt("id")
        UsefulMethods.removeCraftingInDatabase(craftingId)

        location.block.type = Material.AIR

        return true
    }

    /******************************************************************************************************************/
    private fun clearUnusedBlocksCommand(sender: CommandSender): Boolean {
        val unusedBlocks = Mines.access.blocksToRemove

        if (!sender.hasPermission("Mines.ClearCommand")) {
            sender.sendMessage("${ChatColor.RED}Nie masz uprawnień, aby używać tej komendy!")

            return false
        }

        if (unusedBlocks.isEmpty()) {
            sender.sendMessage("${ChatColor.RED}Brak bloków do wyczyszczenia!")

            return  false
        }

        for (location in unusedBlocks) {
            val block = location.block
            if (block.type == Material.BEACON || block.type == Material.CRAFTING_TABLE) {
                location.block.type = Material.AIR
            }
        }

        sender.sendMessage("${ChatColor.GREEN}Wyczyszczono nieużywane bloki")

        return true
    }

    private fun resetCommand(player: Player): Boolean {
        val world = player.world

        //FABLED KINGDOMS VARIABLES
        val playerManager = GameManagement.getPlayerManager()
        val kingdomPlayer = playerManager.getSession(player)
        val kingdom = kingdomPlayer.kingdom

        if (kingdom == null || kingdom.king != player.uniqueId) {
            player.sendMessage("${ChatColor.RED}Nie możesz zresetować kopalni nie będąc zarządcą królestwa!")

            return false
        }

        //WORLD GUARD VARIABLES
        val instance = WorldGuard.getInstance()
        val container = instance.platform.regionContainer

        val regionsManager = container.get(BukkitAdapter.adapt(world)) ?: return false

        val location = player.getTargetBlock(setOf(Material.AIR, Material.GRASS), 10).location
        if(location.block.type != BEACON) {
            player.sendMessage("${ChatColor.RED}Musisz trzymac kursor na sercu kopalni!")

            return false
        }

        val data = UsefulMethods.getMineFromBeaconLocation(location)
        if (data == null || !data.next()) {
            player.sendMessage("${ChatColor.RED}Kopalnia krolestwa ${ChatColor.GOLD}${kingdom.kingdomName} ${ChatColor.RED} nie istnieje!")

            return false
        }

        val kingdomUuid = data.getString("kingdom_id")
        if (kingdomUuid != kingdom.kingdomUuid.toString()) {
            player.sendMessage("${ChatColor.RED}Podana kopalnia należy do innego królestwa!")

            return false
        }

        val mineResetCost = Mines.access.config.getInt("Mine.ResetCost")
        if (kingdom.resourcepoints < mineResetCost) {
            player.sendMessage("${ChatColor.RED}Zbyt mało funduszy na zresetowanie kopalni! Potrzeba ${ChatColor.GOLD}$mineResetCost")

            return false
        }

        val regionName = data.getString("region_name")
        if (!regionsManager.hasRegion(regionName)) {
            player.sendMessage("${ChatColor.RED}Region kopalni krolestwa ${ChatColor.GOLD}" +
                    "${kingdom.kingdomName} ${ChatColor.RED} nie istnieje! Zgłos to administratorowi!")

            return false
        }

        if (!UsefulMethods.resetMapRegionFromFile(regionName, world)) {
            //DO NOT MODIFY ANY FILES FROM "CopiedRegions" DIRECTORY!

            player.sendMessage("${ChatColor.RED}Nie udało się zresetować kopalni! Zgłoś ten problem administratorowi!")
            Bukkit.getLogger().severe("Uszkodzony plik z zapisem regionu! Prawdopodobnie ktoś go zmodyfikował")

            return false
        }

        kingdom.resourcepoints -= mineResetCost

        player.sendMessage("${ChatColor.GREEN}Kopalnia została zresetowana!")
        player.sendMessage("Pobrano ${ChatColor.GOLD}$mineResetCost ${ChatColor.WHITE}punktów zasobów")

        return true
    }

    private fun setCraftingTableTaxAmount(player: Player, args: Array<out String>): Boolean {
        if (!player.hasPermission("Mines.SetTaxationCommand")) {
            player.sendMessage("${ChatColor.RED}Nie masz uprawnień, aby używać tej komendy!")

            return false
        }

        if (args.size != 2) {
            player.sendMessage("${ChatColor.RED}Niepoprawne argumenty!")
            player.sendMessage("${ChatColor.RED}Użycie: \"${ChatColor.GOLD}/km tax <amount>")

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
        val kingdomUuid = data.getString("Kingdom_id")

        val taxAmount: Int
        try { taxAmount = args[1].toInt() }
        catch (exception: NumberFormatException) {
            player.sendMessage("${ChatColor.RED} Niepoprawna kwota podatku!")

            return false
        }

        if (taxAmount == 0 && UsefulMethods.checkIfAnyCraftingIsNotTaxable(kingdomUuid)) {
            player.sendMessage("${ChatColor.RED}Królestwo ma już jeden stół rzemieślniczy zwolniony z podatku!")

            return false
        }

        UsefulMethods.modifyCraftingTableTaxAmount(craftingId, taxAmount)
        player.sendMessage("${ChatColor.GREEN}Zmodyfikowano podatek za ten stół rzemieślniczy!")

        return true
    }

    private fun setCraftingTableLimit(player: Player, args: Array<out String>): Boolean {
        if (!player.hasPermission("Mines.SetCraftingTableLimit")) {
            player.sendMessage("${ChatColor.RED}Nie masz uprawnień, aby używać tej komendy!")

            return false
        }

        if (args.size != 3) {
            player.sendMessage("${ChatColor.RED}Niepoprawne argumenty!")
            player.sendMessage("${ChatColor.RED}Użycie: \"${ChatColor.GOLD}/km limit <kingdom_name> <amount>")

            return false
        }

        val kingdomName = args[1]
        val craftingLimit: Int
        try { craftingLimit = args[2].toInt() }
        catch (exception: NumberFormatException) {
            player.sendMessage("${ChatColor.RED} Niepoprawna ilość stołów rzemieślniczych!")

            return false
        }

        for (kingdom in GameManagement.getKingdomManager().kingdomList.values) {
            if (kingdom.kingdomName != kingdomName)
                continue

            val kingdomId = kingdom.kingdomUuid.toString()
            UsefulMethods.modifyCraftingTableLimit(kingdomId, craftingLimit)

            player.sendMessage("${ChatColor.GREEN}Zmodyfikowano limit stołów rzemieślniczych w królestwie $kingdomName!")
            return true
        }

        player.sendMessage("${ChatColor.RED}Nie znaleziono królestwa o podanej nazwie!")
        return false
    }
}