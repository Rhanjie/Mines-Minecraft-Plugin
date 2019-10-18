package com.github.rhanjie.mines.utilities

import com.sk89q.worldedit.math.BlockVector3
import us.siglerdev.sigler.MySQLUtil

class MineRegionsTableManager : MySQLUtil() {
    init {
        tableName = "mines_region_table"

        val tableContent = LinkedHashMap<String, String>()
        tableContent["id"] = "integer not null auto_increment primary key"
        tableContent["cuboid_name"] = "varchar(40) not null"
        tableContent["kingdom_id"] = "integer not null"

        tableContent["first_point_x"] = "integer not null"
        tableContent["first_point_y"] = "integer not null"
        tableContent["first_point_z"] = "integer not null"
        tableContent["second_point_x"] = "integer not null"
        tableContent["second_point_y"] = "integer not null"
        tableContent["second_point_z"] = "integer not null"

        this.makeTable(tableContent)
    }

    fun addRegion(cuboidName: String, kingdomId: Int, firstPoint: BlockVector3, secondPoint: BlockVector3) {
        this.runStatement("INSERT INTO $tableName cuboid_name, kingdom_id," +
                "first_point_x, first_point_y, first_point_z, second_point_x, second_point_y, second_point_z" +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE player_uuid = ?", cuboidName, kingdomId,
                    firstPoint.blockX, firstPoint.blockY, firstPoint.blockZ,
                    secondPoint.blockX, secondPoint.blockY, secondPoint.blockZ)
    }

    fun removeRegion(cuboidName: String) {
        this.runStatement("DELETE FROM $tableName WHERE cuboid_name = ?", cuboidName)
    }

    fun getMinesList(): MutableList<Any> {
        return this.queryDatabase("SELECT * FROM $tableName")
    }

    fun getMineRegion(cuboidName: String): MutableList<Any> {
        return this.queryDatabase("SELECT * FROM $tableName WHERE cuboid_name = $cuboidName")
    }
}