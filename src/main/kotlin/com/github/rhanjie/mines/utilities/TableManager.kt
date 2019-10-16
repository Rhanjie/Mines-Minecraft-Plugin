package com.github.rhanjie.mines.utilities

//import us.siglerdev.sigler.MySQLUtil

class TableManager {

}

/*class TableManager : MySQLUtil() {
    init {
        tableName = "test_table"

        val tableContent = LinkedHashMap<String, String>()
        tableContent["id"] = "integer not null auto_increment primary key"
        tableContent["player_uuid"] = "varchar(40) not null"

        this.makeTable(tableContent)
    }

    fun addRecord(uuid: String) {
        this.runStatement("INSERT INTO $tableName player_uuid VALUES (?) ON DUPLICATE KEY UPDATE player_uuid = ?", uuid)
    }

    fun removeRecord(uuid: String) {
        this.runStatement("DELETE FROM $tableName WHERE player_uuid = ?", uuid)
    }
}*/