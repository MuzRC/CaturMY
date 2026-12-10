package com.muzrc.caturmy.mario

import com.muzrc.caturmy.mario.worlds.MarioWorldRegistry

object MarioLevels {

    const val ROWS = 14 // Row 0..13 (Row 12 & 13 = lantai utama)
    const val LEVELS_PER_WORLD = 9

    val allLevels: List<MarioLevelDef> by lazy {
        MarioWorldRegistry.packs.flatMap { it.buildLevels() }
    }

    val TOTAL_LEVELS: Int
        get() = allLevels.size

    fun codeForIndex(index: Int): String {
        val safe = index.coerceAtLeast(0)
        val world = (safe / LEVELS_PER_WORLD) + 1
        val stage = (safe % LEVELS_PER_WORLD) + 1
        return "$world-$stage"
    }

    fun getLevel(index: Int): MarioLevelDef {
        return allLevels[index.coerceIn(0, allLevels.lastIndex)]
    }
}
