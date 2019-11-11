package com.github.rhanjie.mines.utilities

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.database.UpdateQuery
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.protection.managers.RegionManager
import com.songoda.kingdoms.constants.kingdom.OfflineKingdom
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.*
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.sql.ResultSet
import java.sql.Time
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*
import kotlin.collections.ArrayList

class UsefulMethods {
    companion object {
        val databaseManager = Mines.access.databaseManager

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

        fun addNewCraftingWithMaterials(kingdomUuid: String, location: Location, materials: ArrayList<String>) {
            var preparedStatement = databaseManager.updateQuery().setQuery(
                "INSERT INTO kingdom_craftings (kingdom_id, " +
                "position_x, position_y, position_z, created_at, last_tax_date) " +
                "VALUES (?, ?, ?, ?, now(), now()) " +
                "ON DUPLICATE KEY UPDATE kingdom_id = kingdom_id;")

            preparedStatement ?: return
            preparedStatement.setString(1, kingdomUuid)

            preparedStatement.setInt(2, location.blockX)
            preparedStatement.setInt(3, location.blockY)
            preparedStatement.setInt(4, location.blockZ)

            preparedStatement.execute()

            val result = this.getCraftingFromLocation(location)
            if (result == null || !result.next())
                return

            val craftingId = result.getInt("id")

            for (materialName in materials) {
                preparedStatement = databaseManager.updateQuery().setQuery(
                    "INSERT INTO kingdom_crafting_recipes (crafting_id, material_name) " +
                    "VALUES (?, ?) ON DUPLICATE KEY UPDATE material_name = material_name;")

                preparedStatement ?: return
                preparedStatement.setInt(1, craftingId)
                preparedStatement.setString(2, materialName)

                preparedStatement.execute()
            }
        }

        fun removeMineFromDatabase(regionName: String) {
            val removeMineRegion = "DELETE FROM mine_regions WHERE region_name = '${regionName}';"
            databaseManager.updateQuery().setQuery(removeMineRegion)!!.execute()
        }

        fun removeCraftingInDatabase(craftingId: Int) {
            val removeCraftingRecipes = "DELETE FROM kingdom_crafting_recipes WHERE crafting_id = ${craftingId};"
            databaseManager.updateQuery().setQuery(removeCraftingRecipes)!!.execute()

            val reoveCraftingsFromMine = "DELETE FROM kingdom_craftings WHERE id = ${craftingId};"
            databaseManager.updateQuery().setQuery(reoveCraftingsFromMine)!!.execute()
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

        fun getMaterialsFromCraftingId(craftingId: Int) : ArrayList<String> {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM kingdom_crafting_recipes WHERE crafting_id = ?")

            preparedStatement ?: return arrayListOf()
            preparedStatement.setInt(1, craftingId)

            query.execute()

            val data = query.resultSet
            data ?: return arrayListOf()

            val materials = arrayListOf<String>()
            while (data.next()) {
                val name = data.getString("material_name")

                materials.add(name)
            }

            return materials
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

        /*fun getKingdomUuidFromLocation(location: Location): String {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT kingdom_id FROM kingdom_craftings " +
                    "INNER JOIN mine_regions ON kingdom_craftings.region_id = mine_regions.id " +
                    "WHERE position_x = ? AND position_y = ? AND position_z = ?")

            preparedStatement ?: return ""
            preparedStatement.setInt(1, location.blockX)
            preparedStatement.setInt(2, location.blockY)
            preparedStatement.setInt(3, location.blockZ)

            query.execute()

            val data = query.resultSet
            data ?: return ""

            while (data.next()) {
                return data.getString("kingdom_id")
            }

            return ""
        }*/

        fun getRegionDataByName(name: String): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM mine_regions WHERE region_name = ?")

            preparedStatement ?: return null
            preparedStatement.setString(1, name)

            query.execute()

            return query.resultSet
        }

        /*fun getCraftingAndRegionDataFromLocation(location: Location): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM kingdom_craftings " +
                    "INNER JOIN mine_regions ON kingdom_craftings.region_id = mine_regions.id " +
                    "WHERE position_x = ? AND position_y = ? AND position_z = ?")

            preparedStatement ?: return null
            preparedStatement.setInt(1, location.blockX)
            preparedStatement.setInt(2, location.blockY)
            preparedStatement.setInt(3, location.blockZ)

            query.execute()

            return query.resultSet
        }*/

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

            val chunks = mutableListOf<Chunk>()
            for (z in firstChunk.z..secondChunk.z) {
                for (x in firstChunk.x..secondChunk.x) {
                    world?.getChunkAt(x, z)?.let { chunks.add(it) }
                }
            }

            return chunks
        }

        fun collectTaxes() {
            Bukkit.getLogger().info("[Mines] Nastał moment pobrania podatków")

            //TODO: Remove duplicate code
            this.collectTaxesForMines()
            this.collectTaxesForCraftingTables()
        }

        private fun collectTaxesForMines() {
            val query = databaseManager.selectQuery()
            query.setQuery("SELECT id, last_tax_date, kingdom_id FROM mine_regions;")
            query.execute()

            val resultSet = query.resultSet
            resultSet ?: return

            val currentTime = LocalDateTime.now()
            val extraHours = Mines.access.config.getLong("Mine.TaxHoursTime")

            val databaseManager = Mines.access.databaseManager
            val transaction = databaseManager.transaction()
            var updateQuery: UpdateQuery

            transaction.start()

            while (resultSet.next()) {
                val regionId = resultSet.getInt(1)
                val time = resultSet.getTimestamp(2).toLocalDateTime().plusHours(extraHours)

                if (currentTime.isAfter(time)) {
                    val kingdomsManager = GameManagement.getKingdomManager()
                    val kingdomUuid = resultSet.getString(3)

                    if (!kingdomsManager.kingdomList.containsKey(UUID.fromString(kingdomUuid))) {
                        Bukkit.getLogger().severe("[Mines] Nie znaleziono podanego krolestwa!")

                        continue
                    }

                    val kingdom = kingdomsManager.kingdomList[UUID.fromString(kingdomUuid)]!!.kingdom
                    val tax = Mines.access.config.getInt("Mine.Tax")
                    val owner = Bukkit.getPlayer(kingdom.king)

                    if (kingdom.resourcepoints < tax) {
                        owner?.sendMessage("${ChatColor.RED}Twoje królestwo nie stać na " +
                                "opłacenie podatku za kopalnię, która została usunięta!")

                        val x = resultSet.getInt("center_point_x").toDouble()
                        val y = resultSet.getInt("center_point_y").toDouble()
                        val z = resultSet.getInt("center_point_z").toDouble()

                        val kingdomWorld = kingdom.home_loc.world
                        val location = Location(kingdomWorld, x, y, z)
                        location.block.type = Material.AIR

                        val instance = WorldGuard.getInstance()
                        val container = instance.platform.regionContainer

                        val regionName = "${kingdom.kingdomUuid}_mine_region"
                        val worldEditWorld = BukkitAdapter.adapt(kingdom.home_loc.world)
                        val regionsManager = container.get(worldEditWorld) ?: return

                        regionsManager.removeRegion(regionName)
                        this.removeMineFromDatabase(regionName)

                        continue
                    }

                    kingdom.resourcepoints -= tax

                    updateQuery = databaseManager.updateQuery() as UpdateQuery
                    updateQuery.setQuery("UPDATE mine_regions SET last_tax_date = '$currentTime' WHERE id = $regionId;")
                    updateQuery.execute()

                    owner?.sendMessage("Pobrano podatek w wysokości ${ChatColor.GOLD}$tax${ChatColor.WHITE} za kopalnię")
                }
            }

            transaction.commit()
        }

        private fun collectTaxesForCraftingTables() {
            val query = databaseManager.selectQuery()
            query.setQuery("SELECT id, last_tax_date, kingdom_id FROM kingdom_craftings ORDER BY created_at DESC;")
            query.execute()

            val resultSet = query.resultSet
            resultSet ?: return

            val currentTime = LocalDateTime.now()
            val extraHours = Mines.access.config.getLong("Mine.TaxHoursTime")

            val databaseManager = Mines.access.databaseManager
            val transaction = databaseManager.transaction()
            var updateQuery: UpdateQuery

            transaction.start()

            while (resultSet.next()) {
                val craftingTableId = resultSet.getInt(1)
                val time = resultSet.getTimestamp(2).toLocalDateTime().plusHours(extraHours)

                if (currentTime.isAfter(time)) {
                    val kingdomsManager = GameManagement.getKingdomManager()
                    val kingdomUuid = resultSet.getString(3)

                    if (!kingdomsManager.kingdomList.containsKey(UUID.fromString(kingdomUuid))) {
                        Bukkit.getLogger().severe("[Mines] Nie znaleziono podanego krolestwa!")

                        continue
                    }

                    val kingdom = kingdomsManager.kingdomList[UUID.fromString(kingdomUuid)]!!.kingdom
                    val tax = Mines.access.config.getInt("Mine.CraftingTableTax")
                    val owner = Bukkit.getPlayer(kingdom.king)

                    if (kingdom.resourcepoints < tax) {
                        owner?.sendMessage("${ChatColor.RED}Twoje królestwo nie stać na " +
                                "opłacenie podatku za stół rzemieślniczy, który został usunięty!")

                        val x = resultSet.getInt("position_x").toDouble()
                        val y = resultSet.getInt("position_y").toDouble()
                        val z = resultSet.getInt("position_z").toDouble()

                        val location = Location(kingdom.home_loc.world, x, y, z)
                        location.block.type = Material.AIR

                        this.removeCraftingInDatabase(craftingTableId)

                        continue
                    }

                    kingdom.resourcepoints -= tax

                    updateQuery = databaseManager.updateQuery() as UpdateQuery
                    updateQuery.setQuery("UPDATE kingdom_craftings SET last_tax_date = '$currentTime' WHERE id = $craftingTableId;")
                    updateQuery.execute()

                    owner?.sendMessage("Pobrano podatek w wysokości ${ChatColor.GOLD}$tax${ChatColor.WHITE} za stół rzemieślniczy")
                }
            }

            transaction.commit()
        }
    }
}