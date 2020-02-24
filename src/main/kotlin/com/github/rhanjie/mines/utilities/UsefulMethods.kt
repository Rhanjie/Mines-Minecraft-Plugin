package com.github.rhanjie.mines.utilities

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.database.UpdateQuery
import com.github.rhanjie.mines.utilities.exceptions.KingdomNotFoundException
import com.github.rhanjie.mines.utilities.exceptions.NotSameWorldsException
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.protection.managers.RegionManager
import com.songoda.kingdoms.constants.kingdom.OfflineKingdom
import com.songoda.kingdoms.manager.game.GameManagement
import com.songoda.kingdoms.manager.game.KingdomManager
import org.bukkit.*
import org.bukkit.block.Biome
import org.bukkit.command.CommandSender
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import java.io.File
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Time
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*
import kotlin.collections.ArrayList
import kotlin.math.max
import kotlin.math.min

class UsefulMethods {
    companion object {
        private val plugin = Mines.access
        private val databaseManager = plugin.databaseManager

        fun isPlayer(sender: CommandSender): Boolean {
            if (sender !is Player) {
                sender.sendMessage("${ChatColor.RED} Tej komendy może używać tylko gracz!")

                return false
            }

            return true
        }

        fun addNewMine(regionName: String, kingdomUuid: String,
                       worldUuid: String, centerPoint: BlockVector3) {
            val query = databaseManager.updateQuery() as UpdateQuery
            val preparedStatement = query.setQuery(
                "INSERT INTO mine_regions (region_name, kingdom_id, world_uuid, " +
                "center_point_x, center_point_y, center_point_z, " +
                "width, height, created_at, last_tax_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, now(), now()) " +
                "ON DUPLICATE KEY UPDATE region_name = region_name;")

            preparedStatement ?: return
            preparedStatement.setString(1, regionName)
            preparedStatement.setString(2, kingdomUuid)
            preparedStatement.setString(3, worldUuid)

            preparedStatement.setInt(4, centerPoint.x)
            preparedStatement.setInt(5, centerPoint.y)
            preparedStatement.setInt(6, centerPoint.z)

            val width = Mines.access.config.getInt("Mine.Width")
            val height = Mines.access.config.getInt("Mine.Height")
            preparedStatement.setInt(7, width)
            preparedStatement.setInt(8, height)

            query.execute()
        }

        fun addNewCrafting(kingdomUuid: String, location: Location, recipeSet: String) {
            val preparedStatement = databaseManager.updateQuery().setQuery(
                "INSERT INTO kingdom_craftings (kingdom_id, recipe_set, tax_amount, " +
                "position_x, position_y, position_z, created_at, last_tax_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, now(), now()) " +
                "ON DUPLICATE KEY UPDATE kingdom_id = kingdom_id;")

            preparedStatement ?: return
            preparedStatement.setString(1, kingdomUuid)
            preparedStatement.setString(2, recipeSet)
            val taxAmount = plugin.config.getInt("Recipes.$recipeSet.Tax")
            preparedStatement.setInt(3, taxAmount)

            preparedStatement.setInt(4, location.blockX)
            preparedStatement.setInt(5, location.blockY)
            preparedStatement.setInt(6, location.blockZ)

            preparedStatement.execute()
        }

        fun removeMineFromDatabase(regionName: String) {
            val removeMineRegion = "DELETE FROM mine_regions WHERE region_name = '${regionName}';"
            databaseManager.updateQuery().setQuery(removeMineRegion)!!.execute()
        }

        fun removeCraftingInDatabase(craftingId: Int) {
            val removeCraftingsFromMine = "DELETE FROM kingdom_craftings WHERE id = $craftingId;"
            databaseManager.updateQuery().setQuery(removeCraftingsFromMine)!!.execute()
        }

        fun removeAllKingdomCraftingsInDatabase(kingdomUuid: String) {
            val removeCraftingsFromMine = "DELETE FROM kingdom_craftings WHERE kingdom_id = '$kingdomUuid';"
            databaseManager.updateQuery().setQuery(removeCraftingsFromMine)!!.execute()
        }

        fun modifyCraftingTableTaxAmount(craftingId: Int, amount: Int) {
            val modifyTaxStatus = "UPDATE kingdom_craftings SET tax_amount = $amount WHERE id = $craftingId;"
            databaseManager.updateQuery().setQuery(modifyTaxStatus)!!.execute()
        }

        fun checkIfAnyCraftingIsNotTaxable(kingdomUuid: String): Boolean {
            val query = databaseManager.selectQuery()
            query.setQuery("SELECT id FROM kingdom_craftings WHERE kingdom_id = '$kingdomUuid' AND tax_amount = 0;")
            query.execute()

            val resultSet = query.resultSet
            if (resultSet == null || !resultSet.next())
                return false

            return true
        }

        fun getCraftingFromLocation(location: Location): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM kingdom_craftings " +
                    "WHERE position_x = ? AND position_y = ? AND position_z = ?;")

            preparedStatement ?: return null
            preparedStatement.setInt(1, location.blockX)
            preparedStatement.setInt(2, location.blockY)
            preparedStatement.setInt(3, location.blockZ)

            query.execute()

            return query.resultSet
        }

        fun getMineFromBeaconLocation(location: Location): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM mine_regions " +
                    "WHERE center_point_x = ? AND center_point_y = ? AND center_point_z = ?")

            preparedStatement ?: return null
            preparedStatement.setInt(1, location.blockX)
            preparedStatement.setInt(2, location.blockY)
            preparedStatement.setInt(3, location.blockZ)

            query.execute()

            return query.resultSet
        }

        fun getCraftingsFromKingdomUuid(kingdomUuid: String): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM kingdom_craftings WHERE kingdom_id = ?;")

            preparedStatement ?: return null
            preparedStatement.setString(1, kingdomUuid)

            query.execute()

            return query.resultSet
        }

        fun getRegionDataByName(name: String): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM mine_regions WHERE region_name = ?")

            preparedStatement ?: return null
            preparedStatement.setString(1, name)

            query.execute()

            return query.resultSet
        }

        fun getMineRegionByKingdomId(kingdomUuid: String): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM mine_regions WHERE kingdom_id = ?")

            preparedStatement ?: return null
            preparedStatement.setString(1, kingdomUuid)

            query.execute()

            return query.resultSet
        }

        fun checkIfCraftingLimitNotExceeded(kingdomId: String): Boolean {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery(
                """SELECT kingdom_craftings.kingdom_id FROM kingdoms_extended INNER JOIN kingdom_craftings 
                ON kingdoms_extended.id = kingdom_craftings.kingdom_id WHERE kingdoms_extended.id = ? 
                HAVING COUNT(kingdom_craftings.id) >= MAX(kingdoms_extended.max_crafting_table_amount)""")

            preparedStatement ?: return true
            preparedStatement.setString(1, kingdomId)

            query.execute()

            val result = query.resultSet
            result ?: return true

            if (!result.next())
                return false

            return true
        }

        fun getKingdomFromName(name: String): OfflineKingdom? {
            val kingdoms = GameManagement.getKingdomManager().kingdomList

            for ((uuid, kingdom) in kingdoms) {
                if (kingdom.kingdomName == name) {
                    return kingdom
                }
            }

            return null
        }

        fun getAllChunksInArea(firstPoint: Location, secondPoint: Location): List<Chunk> {
            if (firstPoint.world != secondPoint.world) {
                Bukkit.getLogger().warning("[MINES] Lokalizacje nie mają tego samego świata!")

                return listOf()
            }

            val firstChunk = firstPoint.chunk
            val secondChunk = secondPoint.chunk

            val world = firstPoint.world
            world ?: listOf<Chunk>()

            val minZ = min(firstChunk.z, secondChunk.z)
            val maxZ = max(firstChunk.z, secondChunk.z)

            val minX = min(firstChunk.x, secondChunk.x)
            val maxX = max(firstChunk.x, secondChunk.x)

            val chunks = mutableListOf<Chunk>()
            for (z in minZ..maxZ) {
                for (x in minX..maxX) {
                    world?.getChunkAt(x, z)?.let { chunks.add(it) }
                }
            }

            return chunks
        }

        fun setBiomeOnArea(firstPoint: Location, secondPoint: Location, biome: Biome) {
            if (firstPoint.world != secondPoint.world) {
                throw NotSameWorldsException("[MINES] Lokalizacje nie mają tego samego świata!")
            }

            val world = firstPoint.world
            world ?: return

            val minZ = min(firstPoint.blockZ, secondPoint.blockZ)
            val maxZ = max(firstPoint.blockZ, secondPoint.blockZ)

            val minX = min(firstPoint.blockX, secondPoint.blockX)
            val maxX = max(firstPoint.blockX, secondPoint.blockX)

            for (z in minZ..maxZ) {
                for (x in minX..maxX) {
                    world.setBiome(x, z, biome)
                }
            }
        }

        fun collectTaxes() {
            Bukkit.getLogger().info("[Mines] Nastał moment pobrania podatków")

            val kingdomsManager = GameManagement.getKingdomManager()
            val databaseManager = Mines.access.databaseManager
            val transaction = databaseManager.transaction()

            var query = Companion.databaseManager.selectQuery()
            query.setQuery("SELECT * FROM mine_regions;")
            query.execute()

            var resultSet = query.resultSet

            transaction.start()

            if (resultSet != null) {
                while (resultSet.next()) {
                    val kingdomUuid = resultSet.getString("kingdom_id")
                    val offlineKingdom = kingdomsManager.kingdomList[UUID.fromString(kingdomUuid)]
                    if (offlineKingdom == null) {
                        Bukkit.getLogger().severe("[Mines] W bazie danych istnieje odwołanie do nieistniejącego królestwa!")

                        continue
                    }

                    val kingdom = offlineKingdom.kingdom
                    val owner = Bukkit.getPlayer(kingdom.king)

                    if (!this.collectTaxesFrom(kingdomsManager, resultSet, "mine_regions", "Mine")) {
                        owner?.sendMessage("${ChatColor.RED}Twoje królestwo nie stać na " +
                                "opłacenie podatku za kopalnię, która została usunięta!")

                        val x = resultSet.getInt("center_point_x").toDouble()
                        val y = resultSet.getInt("center_point_y").toDouble()
                        val z = resultSet.getInt("center_point_z").toDouble()
                        val regionName = resultSet.getString("region_name")

                        val kingdomWorld = kingdom.home_loc.world
                        val location = Location(kingdomWorld, x, y, z)
                        location.block.type = Material.AIR

                        val instance = WorldGuard.getInstance()
                        val container = instance.platform.regionContainer

                        val worldEditWorld = BukkitAdapter.adapt(kingdom.home_loc.world)
                        val regionsManager = container.get(worldEditWorld) ?: return

                        regionsManager.removeRegion(regionName)
                        this.removeMineFromDatabase(regionName)
                    }
                }
            }

            transaction.commit()

            query = databaseManager.selectQuery()
            query.setQuery("SELECT * FROM kingdom_craftings;")
            query.execute()

            resultSet = query.resultSet

            transaction.start()

            if (resultSet != null) {
                while (resultSet.next()) {
                    val objectId = resultSet.getInt("id")
                    val kingdomUuid = resultSet.getString("kingdom_id")
                    val offlineKingdom = kingdomsManager.kingdomList[UUID.fromString(kingdomUuid)]
                    if (offlineKingdom == null) {
                        Bukkit.getLogger().severe("[Mines] W bazie danych istnieje odwołanie do nieistniejącego królestwa!")

                        continue
                    }

                    val kingdom = offlineKingdom.kingdom
                    val owner = Bukkit.getPlayer(kingdom.king)

                    if (!this.collectTaxesFrom(kingdomsManager, resultSet, "kingdom_craftings", "Crafting")) {
                        owner?.sendMessage("${ChatColor.RED}Twoje królestwo nie stać na " +
                        "opłacenie podatku za stół rzemieślniczy, który został usunięty!")

                        val x = resultSet.getInt("position_x").toDouble()
                        val y = resultSet.getInt("position_y").toDouble()
                        val z = resultSet.getInt("position_z").toDouble()

                        val location = Location(kingdom.home_loc.world, x, y, z)
                        location.block.type = Material.AIR

                        this.removeCraftingInDatabase(objectId)
                    }
                }
            }

            transaction.commit()
        }

        private fun collectTaxesFrom(kingdomsManager: KingdomManager, resultSet: ResultSet, table: String, prefix: String): Boolean {
            val currentTime = LocalDateTime.now()
            val extraHours = Mines.access.config.getLong("Mine.TaxHoursTime")

            val updateQuery: UpdateQuery

            try {
                val isTaxable = resultSet.getBoolean("taxable")

                if (!isTaxable)
                    return true
            }

            catch(exception: SQLException) { }

            val regionId = resultSet.getInt("id")
            val time = resultSet.getTimestamp("last_tax_date").toLocalDateTime().plusHours(extraHours)

            if (currentTime.isAfter(time)) {
                val kingdomUuid = resultSet.getString("kingdom_id")

                if (!kingdomsManager.kingdomList.containsKey(UUID.fromString(kingdomUuid))) {
                    throw KingdomNotFoundException("Nie znaleziono podanego krolestwa!")
                }

                val kingdom = kingdomsManager.kingdomList[UUID.fromString(kingdomUuid)]!!.kingdom
                val owner = Bukkit.getPlayer(kingdom.king)
                var tax = 0

                if (table == "mine_regions") {
                    tax = Mines.access.config.getInt("$prefix.Tax")
                }

                try {
                    tax = resultSet.getInt("tax_amount")
                }

                catch(exception: SQLException) {
                    if (table == "kingdom_craftings") {
                        val recipeSet = resultSet.getString("recipe_set")

                        tax = Mines.access.config.getInt("Recipes.$recipeSet.Tax")
                    }
                }

                if (kingdom.resourcepoints < tax) {
                    return false
                }

                kingdom.resourcepoints -= tax

                updateQuery = databaseManager.updateQuery() as UpdateQuery
                updateQuery.setQuery("UPDATE $table SET last_tax_date = '$currentTime' WHERE id = $regionId;")
                updateQuery.execute()

                owner?.sendMessage("Pobrano podatek w wysokości ${ChatColor.GOLD}$tax${ChatColor.WHITE}!")
            }

            return true
        }

        fun saveMapRegionToFile(name: String, firstPoint: Location, secondPoint: Location) {
            val dataFolder = File(plugin.dataFolder.absolutePath + File.separator + "CopiedRegions")
            if (!dataFolder.exists())
                dataFolder.mkdir()

            val file = File(dataFolder.absolutePath, "$name.yml")
            if (file.exists())
                file.delete()

            file.createNewFile()

            val regionData = YamlConfiguration.loadConfiguration(file)
            regionData.options().copyDefaults(true)

            if (firstPoint.world != secondPoint.world) {
                throw NotSameWorldsException("[MINES] Lokalizacje nie mają tego samego świata!")
            }

            val world = firstPoint.world
            world ?: return

            val minZ = min(firstPoint.blockZ, secondPoint.blockZ)
            val maxZ = max(firstPoint.blockZ, secondPoint.blockZ)

            val minX = min(firstPoint.blockX, secondPoint.blockX)
            val maxX = max(firstPoint.blockX, secondPoint.blockX)

            val maxY = world.maxHeight - 1

            var highestLocation: Location
            var blocks: MutableList<String>
            var currentMaterial: Material
            var amount: Int
            val savableBlocks = Mines.access.config.getStringList("Mine.SavableBlocks")

            for (z in minZ..maxZ) {
                for (x in minX..maxX) {
                    highestLocation = Location(world, 0.0, 0.0, 0.0)
                    blocks = mutableListOf()
                    currentMaterial = Material.AIR
                    amount = 1

                    for (y in maxY downTo 1) {
                        if (world.getBlockAt(x, y, z).type != Material.AIR) {
                            highestLocation = Location(world, x.toDouble(), y.toDouble(), z.toDouble())

                            currentMaterial = world.getBlockAt(x, y, z).type
                            amount = 1

                            break
                        }
                    }

                    for (y in highestLocation.y.toInt() - 1 downTo 1) {
                        if (world.getBlockAt(x, y, z).type != currentMaterial) {
                            if (savableBlocks.contains(currentMaterial.name))
                                blocks.add("${currentMaterial.name} $amount")

                            else blocks.add("${Material.STONE.name} $amount")

                            currentMaterial = world.getBlockAt(x, y, z).type
                            amount = 1
                        }

                        else amount += 1
                    }

                    val highestX = highestLocation.blockX
                    val highestY = highestLocation.blockY
                    val highestZ = highestLocation.blockZ
                    regionData.addDefault("Region.$highestX:$highestY:$highestZ", blocks)
                }
            }

            regionData.save(file)
        }

        fun resetMapRegionFromFile(name: String, world: World): Boolean {
            val dataFolder = File(plugin.dataFolder.absolutePath + File.separator + "CopiedRegions")
            val file = File(dataFolder.absolutePath, "$name.yml")

            val regionData = YamlConfiguration.loadConfiguration(file)
            val section = regionData.getConfigurationSection("Region")
            section ?: return false

            var blocks: List<String>

            for (key in section.getKeys(false)) {
                blocks = regionData.getStringList("Region.$key")
                if (blocks.isEmpty())
                    continue

                val axes = key.split(":")
                if (axes.size != 3)
                    return false

                val location = Location(world, axes[0].toDouble(), axes[1].toDouble(), axes[2].toDouble())
                for (element in blocks) {
                    val separatedElements = element.split(" ")
                    if (separatedElements.size != 2)
                        return false

                    val materialName = separatedElements[0]
                    val amount = separatedElements[1].toInt()

                    var material = Material.getMaterial(materialName)
                    if (material == null)
                        material = Material.AIR

                    for (y in 0 until amount) {
                        location.block.type = material
                        location.y -= 1

                        if (location.y <= 0) {
                            location.y = 0.0
                        }
                    }
                }
            }

            return true
        }

        fun modifyCraftingTableLimit(kingdomUuid: String, craftingLimit: Int) {
            val modifyCraftingLimit =
                "INSERT INTO kingdoms_extended(id, max_crafting_table_amount) VALUES ('$kingdomUuid', $craftingLimit) " +
                "ON DUPLICATE KEY UPDATE max_crafting_table_amount = $craftingLimit;"

            databaseManager.updateQuery().setQuery(modifyCraftingLimit)!!.execute()
        }
    }
}