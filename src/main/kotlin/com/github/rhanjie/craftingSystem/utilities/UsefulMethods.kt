package com.github.rhanjie.craftingSystem.utilities

import com.github.rhanjie.craftingSystem.CraftingSystem
import com.github.rhanjie.craftingSystem.utilities.database.UpdateQuery
import com.github.rhanjie.craftingSystem.utilities.exceptions.NotSameWorldsException
import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldguard.WorldGuard
import org.bukkit.*
import org.bukkit.block.Biome
import org.bukkit.command.CommandSender
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import java.io.File
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Timestamp
import java.time.LocalDateTime
import java.util.*
import kotlin.math.max
import kotlin.math.min

class UsefulMethods {
    companion object {
        private val plugin = CraftingSystem.access
        private val databaseManager = plugin.databaseManager

        fun isPlayer(sender: CommandSender): Boolean {
            if (sender !is Player) {
                sender.sendMessage("${ChatColor.RED} Tej komendy może używać tylko gracz!")

                return false
            }

            return true
        }

        fun addNewCrafting(ownerUuid: String, location: Location, recipeSet: String) {
            val preparedStatement = databaseManager.updateQuery().setQuery(
                "INSERT INTO craftings (owner_id, recipe_set, tax_amount, " +
                "position_x, position_y, position_z, created_at, last_tax_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, now(), now()) " +
                "ON DUPLICATE KEY UPDATE owner_id = owner_id;")

            preparedStatement ?: return
            preparedStatement.setString(1, ownerUuid)
            preparedStatement.setString(2, recipeSet)
            val taxAmount = plugin.config.getInt("Recipes.$recipeSet.Tax")
            preparedStatement.setInt(3, taxAmount)

            preparedStatement.setInt(4, location.blockX)
            preparedStatement.setInt(5, location.blockY)
            preparedStatement.setInt(6, location.blockZ)

            preparedStatement.execute()
        }

        fun removeCraftingInDatabase(craftingId: Int) {
            val removeCraftingsFromMine = "DELETE FROM craftings WHERE id = $craftingId;"
            databaseManager.updateQuery().setQuery(removeCraftingsFromMine)!!.execute()
        }

        fun modifyCraftingTableTaxAmount(craftingId: Int, amount: Int) {
            val modifyTaxStatus = "UPDATE craftings SET tax_amount = $amount WHERE id = $craftingId;"
            databaseManager.updateQuery().setQuery(modifyTaxStatus)!!.execute()
        }

        fun checkIfAnyCraftingIsNotTaxable(ownerUuid: String): Boolean {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT id FROM craftings WHERE owner_id = ? AND tax_amount = 0;")

            preparedStatement ?: return false
            preparedStatement.setString(1, ownerUuid)

            query.execute()

            val resultSet = query.resultSet
            if (resultSet == null || !resultSet.next())
                return false

            return true
        }

        fun getCraftingFromLocation(location: Location): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM craftings " +
                    "WHERE position_x = ? AND position_y = ? AND position_z = ?;")

            preparedStatement ?: return null
            preparedStatement.setInt(1, location.blockX)
            preparedStatement.setInt(2, location.blockY)
            preparedStatement.setInt(3, location.blockZ)

            query.execute()

            return query.resultSet
        }

        fun getCraftingsFromOwnerUuid(ownerUuid: String): ResultSet? {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM craftings WHERE owner_id = ?;")

            preparedStatement ?: return null
            preparedStatement.setString(1, ownerUuid)

            query.execute()

            return query.resultSet
        }

        fun checkIfCraftingLimitNotExceeded(ownerUuid: String): Boolean {
            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery(
                """SELECT craftings.owner_id FROM crafting_players INNER JOIN craftings 
                ON crafting_players.id = craftings.owner_id WHERE crafting_players.id = ? 
                HAVING COUNT(craftings.id) >= MAX(crafting_players.max_crafting_table_amount)""")

            preparedStatement ?: return true
            preparedStatement.setString(1, ownerUuid)

            query.execute()

            val result = query.resultSet
            result ?: return true

            if (!result.next())
                return false

            return true
        }

        fun collectTaxes() {
            Bukkit.getLogger().info("[CraftingSystem] Nastał moment pobrania podatków")

            val databaseManager = CraftingSystem.access.databaseManager
            val transaction = databaseManager.transaction()

            val query = databaseManager.selectQuery()
            query.setQuery("SELECT * FROM craftings;")
            query.execute()

            val resultSet = query.resultSet

            transaction.start()

            if (resultSet != null) {
                while (resultSet.next()) {
                    val objectId = resultSet.getInt("id")
                    val ownerUuid = resultSet.getString("owner_id")

                    //val owner = Bukkit.getOfflinePlayer(UUID.fromString(ownerUuid))
                    val owner = Bukkit.getPlayer(UUID.fromString(ownerUuid))

                    if (owner == null) {
                        Bukkit.getLogger().warning("[CraftingSystem] Nie znaleziono gracza o uuid '$ownerUuid'!")

                        continue
                    }

                    if (!this.collectTaxesFrom(owner, resultSet, "craftings", "Crafting")) {
                        owner.sendMessage("${ChatColor.RED}Twoje królestwo nie stać na " +
                            "opłacenie podatku za stół rzemieślniczy, który został usunięty!")

                        val worldUuid = resultSet.getString("world")
                        val world = Bukkit.getWorld(worldUuid)

                        if (world == null) {
                            Bukkit.getLogger().warning("[CraftingSystem] Nie znaleziono swiata o uuid '$ownerUuid'!")

                            continue
                        }

                        val x = resultSet.getInt("position_x").toDouble()
                        val y = resultSet.getInt("position_y").toDouble()
                        val z = resultSet.getInt("position_z").toDouble()

                        val location = Location(world, x, y, z)
                        location.block.type = Material.AIR

                        this.removeCraftingInDatabase(objectId)
                    }
                }
            }

            transaction.commit()
        }

        private fun collectTaxesFrom(owner: Player, resultSet: ResultSet, table: String, prefix: String): Boolean {
            val currentTime = LocalDateTime.now()
            val extraHours = CraftingSystem.access.config.getLong("Crafting.TaxHoursTime")

            val updateQuery: UpdateQuery

            try {
                val isTaxable = resultSet.getBoolean("taxable")
                if (!isTaxable) {
                    return true
                }
            }

            catch(exception: SQLException) {
                return false
            }

            val regionId = resultSet.getInt("id")
            val time = resultSet.getTimestamp("last_tax_date").toLocalDateTime().plusHours(extraHours)

            if (currentTime.isAfter(time)) {
                val tax = try { resultSet.getInt("tax_amount") }

                catch(exception: SQLException) {
                    val recipeSet = resultSet.getString("recipe_set")

                    CraftingSystem.access.config.getInt("Recipes.$recipeSet.Tax")
                }

                //TODO: Check player balance and take tax value

                updateQuery = databaseManager.updateQuery()
                val preparedStatement = updateQuery.setQuery("UPDATE craftings SET last_tax_date = ? WHERE id = ?;")

                preparedStatement ?: return false
                preparedStatement.setTimestamp(1, Timestamp.valueOf(currentTime))
                preparedStatement.setInt(2, regionId)

                updateQuery.execute()

                owner.sendMessage("Pobrano podatek w wysokości ${ChatColor.GOLD}$tax${ChatColor.WHITE}!")
            }

            return true
        }

        fun modifyCraftingTableLimit(ownerUuid: String, craftingLimit: Int) {
            val modifyCraftingLimit =
                "INSERT INTO crafting_players(id, max_crafting_table_amount) VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE max_crafting_table_amount = ?;"

            val query = databaseManager.updateQuery()
            val preparedStatement = query.setQuery(modifyCraftingLimit)

            preparedStatement ?: return
            preparedStatement.setString(1, ownerUuid)
            preparedStatement.setInt(2, craftingLimit)
            preparedStatement.setInt(3, craftingLimit)

            query.execute()
        }
    }
}