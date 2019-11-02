package com.github.rhanjie.mines.utilities

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.database.UpdateQuery
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldguard.protection.managers.RegionManager
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Location
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.sql.ResultSet
import java.sql.Time
import java.time.LocalTime
import java.util.*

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

        fun addNewMine(regionName: String, kingdomUuid: String, worldUuid: String, firstPoint: BlockVector3, secondPoint: BlockVector3) {
            val query = databaseManager.updateQuery() as UpdateQuery
            val preparedStatement = query.setQuery(
                "INSERT INTO mine_regions (region_name, kingdom_id, world_uuid, " +
                "first_point_x, first_point_y, first_point_z, " +
                "second_point_x, second_point_y, second_point_z, created_at, last_tax_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, now(), now()) " +
                "ON DUPLICATE KEY UPDATE region_name = region_name;")

            preparedStatement ?: return
            preparedStatement.setString(1, regionName)
            preparedStatement.setString(2, kingdomUuid)
            preparedStatement.setString(3, worldUuid)

            preparedStatement.setInt(4, firstPoint.x)
            preparedStatement.setInt(5, firstPoint.y)
            preparedStatement.setInt(6, firstPoint.z)

            preparedStatement.setInt(7, secondPoint.x)
            preparedStatement.setInt(8, secondPoint.y)
            preparedStatement.setInt(9, secondPoint.z)

            query.execute()
        }

        fun addNewCraftingWithMaterials(regionName: String, kingdomUuid: String, location: Location, materials: Map<String, Int>) {
            var result = this.getRegionDataByName(regionName)
            if (result == null || !result.next())
                return

            val regionId = result.getInt("id")

            var preparedStatement = databaseManager.updateQuery().setQuery(
                "INSERT INTO mine_craftings (region_id, region_name, " +
                "position_x, position_y, position_z, created_at, last_tax_date) " +
                "VALUES (?, ?, ?, ?, ?, now(), now()) " +
                "ON DUPLICATE KEY UPDATE region_name = region_name;")

            preparedStatement ?: return
            preparedStatement.setInt(1, regionId)
            preparedStatement.setString(2, regionName)

            preparedStatement.setInt(3, location.blockX)
            preparedStatement.setInt(4, location.blockY)
            preparedStatement.setInt(5, location.blockZ)

            preparedStatement.execute()

            result = this.getCraftingFromLocation(location)
            if (result == null || !result.next())
                return

            val craftingId = result.getInt("id")

            for ((material, cooldown) in materials) {
                preparedStatement = databaseManager.updateQuery().setQuery(
                    "INSERT INTO mine_crafting_recipes (crafting_id, region_name, material_name, cooldown) " +
                    "VALUES (?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE region_name = region_name;")

                preparedStatement ?: return
                preparedStatement.setInt(1, craftingId)
                preparedStatement.setString(2, regionName)

                preparedStatement.setString(3, material)
                preparedStatement.setInt(4, cooldown)

                preparedStatement.execute()
            }
        }

        fun removeMineFromDatabase(regionName: String) {
            val removeCraftingRecipes = "DELETE FROM mine_crafting_recipes WHERE region_name = ${regionName};"
            databaseManager.updateQuery().setQuery(removeCraftingRecipes)!!.execute()

            val reoveCraftingsFromMine = "DELETE FROM mine_craftings WHERE region_name = ${regionName};"
            databaseManager.updateQuery().setQuery(reoveCraftingsFromMine)!!.execute()

            val reoveMineRegion = "DELETE FROM mine_regions WHERE region_name = ${regionName};"
            databaseManager.updateQuery().setQuery(reoveMineRegion)!!.execute()
        }

        fun getCraftingFromLocation(location: Location): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM mine_craftings " +
                    "WHERE position_x = ? AND position_y = ? AND position_z = ?;")

            preparedStatement ?: return null
            preparedStatement.setInt(1, location.blockX)
            preparedStatement.setInt(2, location.blockY)
            preparedStatement.setInt(3, location.blockZ)

            query.execute()

            return query.resultSet
        }

        fun getMaterialsFromCraftingId(craftingId: Int) : Map<String, Int> {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM mine_crafting_recipes WHERE crafting_id = ?")

            preparedStatement ?: return mapOf()
            preparedStatement.setInt(1, craftingId)

            query.execute()

            val data = query.resultSet
            data ?: return mapOf()

            val materials = mutableMapOf<String, Int>()
            while (data.next()) {
                val name = data.getString("material_name")
                val cooldown = data.getInt("cooldown")

                materials[name] = cooldown
            }

            return materials
        }

        fun getKingdomUuidFromCrafting(location: Location): String {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT kingdom_id FROM mine_craftings " +
                    "INNER JOIN mine_regions ON mine_craftings.region_id = mine_regions.id " +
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
        }

        fun getRegionDataByName(name: String): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM mine_regions WHERE region_name = ?")

            preparedStatement ?: return null
            preparedStatement.setString(1, name)

            query.execute()

            return query.resultSet
        }

        fun getCraftingAndRegionDataFromLocation(location: Location): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM mine_craftings " +
                    "INNER JOIN mine_regions ON mine_craftings.region_id = mine_regions.id " +
                    "WHERE position_x = ? AND position_y = ? AND position_z = ?")

            preparedStatement ?: return null
            preparedStatement.setInt(1, location.blockX)
            preparedStatement.setInt(2, location.blockY)
            preparedStatement.setInt(3, location.blockZ)

            query.execute()

            return query.resultSet
        }

        //TODO: Optimize that method
        fun collectTaxes() {
            Bukkit.broadcast("checkIfIsTaxCollection()", "*")
            Bukkit.getLogger().info("checkIfIsTaxCollection()")

            this.collectTaxesForMines()
            this.collectTaxesForCraftingTables()
        }

        private fun collectTaxesForMines() {
            val query = databaseManager.selectQuery()
            query.setQuery("SELECT kingdom_id, last_tax_date FROM mine_regions;")
            query.execute()

            val resultSet = query.resultSet
            resultSet ?: return

            val currentTime = Time.valueOf(LocalTime.now())
            val extraHours = Mines.access.config.getLong("Mine.TaxHoursTime")

            while (resultSet.next()) {
                val time = resultSet.getTime(2)
                time.toLocalTime().plusHours(extraHours)

                if (currentTime.after(time)) {
                    val kingdomsManager = GameManagement.getKingdomManager()
                    val kingdomUuid = resultSet.getString(1)

                    //val kingdom = kingdomsManager.getOfflineKingdom(kingdomUuid).kingdom
                    if (!kingdomsManager.kingdomList.containsKey(UUID.fromString(kingdomUuid))) {
                        Bukkit.getLogger().severe("Nie znaleziono podanego krolestwa!")

                        continue
                    }

                    val kingdom = kingdomsManager.kingdomList[UUID.fromString(kingdomUuid)]!!.kingdom
                    val tax = Mines.access.config.getInt("Mine.Tax")
                    val owner = Bukkit.getPlayer(kingdom.king)

                    if (kingdom.resourcepoints < tax) {
                        owner?.sendMessage("${ChatColor.RED}Twoje królestwo nie stać na opłacenie podatku!")

                        continue
                    }

                    kingdom.resourcepoints -= tax

                    owner?.sendMessage("Pobrano podatek w wysokości $tax za stół rzemieślniczy")
                }
            }
        }

        private fun collectTaxesForCraftingTables() {
            val query = databaseManager.selectQuery()
            query.setQuery("SELECT mine_regions.kingdom_id, mine_craftings.last_tax_date " +
                    "FROM mine_craftings INNER JOIN mine_regions ON region_id = mine_regions.id;")
            query.execute()

            val resultSet = query.resultSet
            resultSet ?: return

            val currentTime = Time.valueOf(LocalTime.now())
            val extraHours = Mines.access.config.getLong("Mine.TaxHoursTime")

            while (resultSet.next()) {
                val time = resultSet.getTime(2)
                time.toLocalTime().plusHours(extraHours)

                if (currentTime.after(time)) {
                    val kingdomsManager = GameManagement.getKingdomManager()
                    val kingdomUuid = resultSet.getString(1)

                    if (!kingdomsManager.kingdomList.containsKey(UUID.fromString(kingdomUuid))) {
                        Bukkit.getLogger().severe("Nie znaleziono podanego krolestwa!")

                        continue
                    }

                    val kingdom = kingdomsManager.kingdomList[UUID.fromString(kingdomUuid)]!!.kingdom
                    val tax = Mines.access.config.getInt("Mine.CraftingTableTax")
                    val owner = Bukkit.getPlayer(kingdom.king)

                    if (kingdom.resourcepoints < tax) {
                        owner?.sendMessage("${ChatColor.RED}Twoje królestwo nie stać na opłacenie podatku!")

                        continue
                    }

                    kingdom.resourcepoints -= tax
                    owner?.sendMessage("Pobrano podatek w wysokości $tax za stół rzemieślniczy")
                }
            }
        }
    }
}