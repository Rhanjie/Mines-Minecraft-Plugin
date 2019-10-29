package com.github.rhanjie.mines.utilities.cache

import com.sk89q.worldedit.math.BlockVector3

class MineRegionCrafting constructor(val id: Int,
                                     val regionId: Int,
                                     val regionName: String,
                                     val position: BlockVector3,
                                     val createdAt: String) {

    val allowedMaterials = mutableMapOf<String, Int>()

}