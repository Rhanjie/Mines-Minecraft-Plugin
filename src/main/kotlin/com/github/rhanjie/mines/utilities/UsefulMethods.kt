package com.github.rhanjie.mines.utilities

import com.github.rhanjie.mines.Mines
import com.github.rhanjie.mines.utilities.database.UpdateQuery
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldguard.protection.managers.RegionManager
import com.songoda.kingdoms.manager.game.GameManagement
import org.bukkit.ChatColor
import org.bukkit.Location
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class UsefulMethods {
    companion object {
        fun isPlayer(sender: CommandSender): Boolean {
            if (sender !is Player) {
                sender.sendMessage("${ChatColor.RED} Tej komendy może używać tylko gracz!")

                return false
            }

            return true
        }

        fun addNewMine(regionName: String, kingdomUuid: String, worldUuid: String, firstPoint: BlockVector3, secondPoint: BlockVector3) {
            val databaseManager = Mines.access.databaseManager

            val query = databaseManager.updateQuery() as UpdateQuery
            val preparedStatement = query.setQuery(
                "INSERT INTO mine_regions (region_name, kingdom_id, world_uuid, " +
                "first_point_x, first_point_y, first_point_z, " +
                "second_point_x, second_point_y, second_point_z, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, now()) " +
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

        fun addNewCraftingWithMaterials(regionName: String, kingdomUuid: String, location: BlockVector3, materials: Map<String, Int>) {
            val databaseManager = Mines.access.databaseManager

            var preparedStatement = databaseManager.updateQuery().setQuery(
                "INSERT INTO mine_craftings (region_id, region_name, " +
                "position_x, position_y, position_z, created_at) " +
                "VALUES (?, ?, ?, ?, ?, now()) " +
                "ON DUPLICATE KEY UPDATE region_name = region_name;")

            preparedStatement ?: return
            //TODO: Get region id
            preparedStatement.setInt(1, 1)
            preparedStatement.setString(2, regionName)

            preparedStatement.setInt(3, location.x)
            preparedStatement.setInt(4, location.y)
            preparedStatement.setInt(5, location.z)

            preparedStatement.execute()

            for ((material, cooldown) in materials) {
                preparedStatement = databaseManager.updateQuery().setQuery(
                    "INSERT INTO mine_crafting_recipes (crafting_id, region_name, material_name, cooldown) " +
                    "VALUES (?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE region_name = region_name;")

                preparedStatement ?: return
                //TODO: Get crafting id
                preparedStatement.setInt(1, 3)
                preparedStatement.setString(2, regionName)

                preparedStatement.setString(3, material)
                preparedStatement.setInt(4, cooldown)

                preparedStatement.execute()
            }

            /*
            CREATE TABLE IF NOT EXISTS mine_crafting_recipes(id int AUTO_INCREMENT NOT NULL PRIMARY KEY, " +
            "material_name varchar(40) not null, cooldown int not null, crafting_id int not null, region_name varchar(40) not null " +
            "KEY crafting_id (crafting_id), FOREIGN KEY (crafting_id) REFERENCES mine_craftings(id))" +
            "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"
             */
        }

        fun removeMineFromDatabase(regionName: String) {
            val databaseManager = Mines.access.databaseManager

            val removeCraftingRecipes = "DELETE FROM mine_crafting_recipes WHERE region_name = ${regionName};"
            databaseManager.updateQuery().setQuery(removeCraftingRecipes)!!.execute()

            val reoveCraftingsFromMine = "DELETE FROM mine_craftings WHERE region_name = ${regionName};"
            databaseManager.updateQuery().setQuery(reoveCraftingsFromMine)!!.execute()

            val reoveMineRegion = "DELETE FROM mine_regions WHERE region_name = ${regionName};"
            databaseManager.updateQuery().setQuery(reoveMineRegion)!!.execute()
        }
    }
}