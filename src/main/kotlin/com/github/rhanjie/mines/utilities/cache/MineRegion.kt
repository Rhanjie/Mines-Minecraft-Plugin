package com.github.rhanjie.mines.utilities.cache

import com.sk89q.worldedit.math.BlockVector3

class MineRegion constructor(val id: Int,
                             val kingdomId: Int,
                             val regionName: String,
                             val worldUuid: String,
                             val firstPoint: BlockVector3,
                             val secondPoint: BlockVector3,
                             val createdAt: String) {

    val craftingList = mutableListOf<MineRegionCrafting>()
}