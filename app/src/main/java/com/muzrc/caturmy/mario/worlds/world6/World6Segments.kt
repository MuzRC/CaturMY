package com.muzrc.caturmy.mario.worlds.world6

import com.muzrc.caturmy.mario.*

/**
 * Pembina segmen modular untuk tahap maraton World 6 (~1,250 kolum • ~5 minit).
 * Setiap segmen mengembalikan kolum seterusnya (nextCol) dengan jarak lompatan
 * diuji selamat untuk semua tahap kesukaran.
 */
internal class World6Builder(val widthCols: Int) {
    val grid: Array<Array<TileType>> = createEmptyGrid(widthCols)
    val coins: MutableList<Pair<Int, Int>> = mutableListOf()
    val enemies: MutableList<Triple<Int, Int, EnemyKind>> = mutableListOf()
    val checkpoints: MutableList<Int> = mutableListOf()

    fun addCoinArc(startCol: Int, peakRow: Int, count: Int = 3) {
        for (i in 0 until count) {
            val c = startCol + i
            if (c !in 1 until widthCols - 1) continue
            val drop = if (count >= 3 && (i == 0 || i == count - 1)) 1 else 0
            coins.add(c to (peakRow + drop).coerceIn(2, MarioLevels.ROWS - 3))
        }
    }

    fun addCoinRow(fromCol: Int, toCol: Int, row: Int, step: Int = 1) {
        var c = fromCol
        while (c <= toCol) {
            if (c in 1 until widthCols - 1) coins.add(c to row)
            c += step
        }
    }

    fun addEnemy(col: Int, row: Int, kind: EnemyKind) {
        if (col in 4 until widthCols - 4) {
            enemies.add(Triple(col, row, kind))
        }
    }

    /** Segmen Permulaan Selamat + Kuasa Awal */
    fun segStartPlaza(startCol: Int = 0): Int {
        val endCol = startCol + 27
        fillGround(grid, startCol, endCol)
        grid[8][startCol + 8] = TileType.BRICK
        grid[8][startCol + 9] = TileType.QUESTION_POWER
        grid[8][startCol + 10] = TileType.QUESTION_COIN
        grid[8][startCol + 11] = TileType.BRICK
        grid[5][startCol + 10] = TileType.QUESTION_COIN
        addCoinRow(startCol + 13, startCol + 16, 7)
        addEnemy(startCol + 16, 11, EnemyKind.GOOMBA)
        placePipe(grid, startCol + 21, 2)
        addEnemy(startCol + 25, 11, EnemyKind.GOOMBA)
        return endCol + 1
    }

    /** Pulau Bendera Semakan (Checkpoint) Selamat + Kotak Kuasa Zon Baru */
    fun segCheckpointIsland(startCol: Int, withPowerUp: Boolean = true): Int {
        val endCol = startCol + 17
        fillGround(grid, startCol, endCol)
        val cpCol = startCol + 6
        checkpoints.add(cpCol)
        if (withPowerUp) {
            grid[8][cpCol + 4] = TileType.HARD_BLOCK
            grid[8][cpCol + 5] = TileType.QUESTION_POWER
            grid[8][cpCol + 6] = TileType.HARD_BLOCK
        }
        addCoinArc(cpCol + 4, 6, 3)
        return endCol + 1
    }

    /** Segmen Jurang Sungai / Batu Loncatan Berirama (jurang maks 3 petak) */
    fun segSteppingRavine(startCol: Int, islands: Int = 4, gapSize: Int = 3, withEnemies: Boolean = true): Int {
        var c = startCol
        val safeGap = gapSize.coerceIn(2, 3)
        fillGround(grid, c, c + 4)
        c += 5
        for (i in 0 until islands) {
            addCoinArc(c, 7 - (i % 2), safeGap)
            c += safeGap
            val islandW = if (i % 2 == 0) 4 else 3
            val row = if (i % 2 == 0) 9 else 8
            placePlatform(grid, row, c, c + islandW - 1, TileType.HARD_BLOCK)
            if (withEnemies && islandW >= 4) {
                addEnemy(c + 2, row - 1, if (i % 2 == 0) EnemyKind.GOOMBA else EnemyKind.KOOPA)
            } else {
                addCoinRow(c, c + islandW - 1, row - 2)
            }
            c += islandW
        }
        addCoinArc(c, 7, safeGap)
        c += safeGap
        fillGround(grid, c, c + 6)
        return c + 7
    }

    /** Segmen Koridor Paip Berkembar + Musuh Rondaan */
    fun segPipeRun(startCol: Int, pipeHeights: List<Int>, includeCoinQ: Boolean = true): Int {
        val span = pipeHeights.size * 9 + 8
        val endCol = startCol + span - 1
        fillGround(grid, startCol, endCol)
        var c = startCol + 4
        pipeHeights.forEachIndexed { idx, h ->
            val safeH = h.coerceIn(2, 4)
            placePipe(grid, c, safeH)
            if (idx < pipeHeights.lastIndex) {
                val mid = c + 4
                addEnemy(mid, 11, if (idx % 2 == 0) EnemyKind.GOOMBA else EnemyKind.KOOPA)
                if (includeCoinQ && idx % 2 == 0) {
                    grid[7][mid] = TileType.QUESTION_COIN
                } else {
                    addCoinArc(c + 3, 6, 3)
                }
            }
            c += 9
        }
        return endCol + 1
    }

    /** Segmen Teres Bertingkat (Laluan Atas Syiling vs Laluan Bawah Laju) */
    fun segMultiTierTerrace(startCol: Int, lengthCols: Int = 52, bonusPower: Boolean = false): Int {
        val endCol = startCol + lengthCols - 1
        fillGround(grid, startCol, endCol)

        // Aras tengah (row 8)
        placePlatform(grid, 8, startCol + 6, startCol + 18, TileType.BRICK)
        grid[8][startCol + 12] = TileType.QUESTION_COIN
        addCoinRow(startCol + 7, startCol + 17, 7, step = 2)
        addEnemy(startCol + 11, 11, EnemyKind.GOOMBA)
        addEnemy(startCol + 16, 7, EnemyKind.KOOPA)

        // Aras tinggi (row 5)
        placePlatform(grid, 5, startCol + 16, startCol + 30, TileType.HARD_BLOCK)
        addCoinRow(startCol + 17, startCol + 29, 3, step = 2)
        addEnemy(startCol + 24, 4, EnemyKind.GOOMBA)

        // Aras tengah kedua (row 8)
        placePlatform(grid, 8, startCol + 28, startCol + 41, TileType.BRICK)
        grid[8][startCol + 34] = if (bonusPower) TileType.QUESTION_POWER else TileType.QUESTION_COIN
        addEnemy(startCol + 26, 11, EnemyKind.KOOPA)
        addEnemy(startCol + 34, 11, EnemyKind.GOOMBA)
        addEnemy(startCol + 38, 7, EnemyKind.KOOPA)

        // Paip keluar segmen
        placePipe(grid, endCol - 5, 3)
        return endCol + 1
    }

    /** Segmen Lembah Tangga Piramid & Jambatan Syiling Atas */
    fun segPyramidValley(startCol: Int, steps: Int = 4, pitWidth: Int = 3): Int {
        val safeSteps = steps.coerceIn(3, 5)
        val safePit = pitWidth.coerceIn(2, 3)
        val leftEnd = startCol + safeSteps + 6
        fillGround(grid, startCol, leftEnd)
        placeStairs(grid, startCol + 4, safeSteps, ascending = true)
        addEnemy(startCol + 2, 11, EnemyKind.GOOMBA)

        val pitStart = leftEnd + 1
        val rightStart = pitStart + safePit
        addCoinArc(pitStart, 6, safePit)

        // Jambatan syiling tinggi atas piramid
        placePlatform(grid, 5, leftEnd - 1, rightStart + 2, TileType.BRICK)
        addCoinRow(leftEnd - 1, rightStart + 2, 3)

        val rightEnd = rightStart + safeSteps + 12
        fillGround(grid, rightStart, rightEnd)
        placeStairs(grid, rightStart + 2, safeSteps, ascending = false)
        addEnemy(rightStart + safeSteps + 5, 11, EnemyKind.KOOPA)
        addEnemy(rightStart + safeSteps + 9, 11, EnemyKind.GOOMBA)
        return rightEnd + 1
    }

    /** Segmen Lorong Gua / Bumbung Lumut + Poket Syiling */
    fun segCavernOverhang(startCol: Int, lengthCols: Int = 56): Int {
        val endCol = startCol + lengthCols - 1
        // Siling batu berlumut di bahagian atas
        for (c in (startCol + 3)..(endCol - 3)) {
            grid[0][c] = TileType.HARD_BLOCK
            if (c % 4 != 0) grid[1][c] = TileType.BRICK
        }
        // 2 jurang kecil 3 petak di dalam lorong
        val g1 = startCol + 18
        val g2 = startCol + 37
        fillGround(grid, startCol, g1 - 1)
        fillGround(grid, g1 + 3, g2 - 1)
        fillGround(grid, g2 + 3, endCol)

        addCoinArc(g1, 8, 3)
        addCoinArc(g2, 8, 3)

        placePlatform(grid, 8, startCol + 6, startCol + 14, TileType.BRICK)
        grid[8][startCol + 10] = TileType.QUESTION_COIN
        addCoinRow(startCol + 7, startCol + 13, 6)
        addEnemy(startCol + 11, 11, EnemyKind.GOOMBA)

        placePlatform(grid, 8, g1 + 6, g2 - 4, TileType.BRICK)
        grid[8][g1 + 10] = TileType.QUESTION_COIN
        addEnemy(g1 + 8, 11, EnemyKind.KOOPA)
        addEnemy(g1 + 13, 7, EnemyKind.GOOMBA)

        placePipe(grid, g2 + 7, 3)
        addEnemy(g2 + 12, 11, EnemyKind.KOOPA)
        return endCol + 1
    }

    /** Segmen Laluan Bercabang Atas / Bawah Merentas Jurang Luas */
    fun segSplitBridge(startCol: Int, spans: Int = 3): Int {
        var c = startCol
        fillGround(grid, c, c + 5)
        placeStairs(grid, c + 2, 3, ascending = true)
        c += 6

        for (i in 0 until spans) {
            c += 2
            // Laluan bawah (cepat, blok keras)
            placePlatform(grid, 10, c, c + 6, TileType.HARD_BLOCK)
            addEnemy(c + 3, 9, if (i % 2 == 0) EnemyKind.GOOMBA else EnemyKind.KOOPA)
            // Laluan atas (selamat + banyak syiling)
            placePlatform(grid, 6, c + 1, c + 5, TileType.BRICK)
            grid[6][c + 3] = TileType.QUESTION_COIN
            addCoinRow(c + 1, c + 5, 4)
            c += 7
        }
        c += 2
        fillGround(grid, c, c + 6)
        return c + 7
    }

    /** Segmen Kombo Koopa (Lorong Tendang Cengkerang) */
    fun segKoopaAlley(startCol: Int, lengthCols: Int = 46, bonusPower: Boolean = false): Int {
        val endCol = startCol + lengthCols - 1
        fillGround(grid, startCol, endCol)
        placePipe(grid, startCol + 3, 2)

        // Koopa pertama untuk ditendang menyapu barisan Goomba di depan!
        addEnemy(startCol + 9, 11, EnemyKind.KOOPA)
        addEnemy(startCol + 15, 11, EnemyKind.GOOMBA)
        addEnemy(startCol + 19, 11, EnemyKind.GOOMBA)
        addEnemy(startCol + 23, 11, EnemyKind.GOOMBA)
        addEnemy(startCol + 27, 11, EnemyKind.KOOPA)

        placePlatform(grid, 8, startCol + 12, startCol + 30, TileType.BRICK)
        grid[8][startCol + 18] = if (bonusPower) TileType.QUESTION_POWER else TileType.QUESTION_COIN
        grid[8][startCol + 24] = TileType.QUESTION_COIN
        addCoinRow(startCol + 13, startCol + 29, 6, step = 2)

        placePipe(grid, endCol - 6, 3)
        addEnemy(endCol - 2, 11, EnemyKind.GOOMBA)
        return endCol + 1
    }

    /** Segmen Larian Pecut Berjurang (Rentak Laju) */
    fun segSprintHops(startCol: Int, hops: Int = 5): Int {
        var c = startCol
        for (i in 0 until hops) {
            val landW = if (i % 2 == 0) 9 else 7
            fillGround(grid, c, c + landW - 1)
            if (i % 2 == 0) {
                addEnemy(c + landW - 3, 11, if (i % 4 == 0) EnemyKind.KOOPA else EnemyKind.GOOMBA)
                grid[8][c + 3] = TileType.QUESTION_COIN
            } else {
                placePipe(grid, c + 2, 2 + (i % 2))
            }
            c += landW
            addCoinArc(c, 8, 3)
            c += 3
        }
        fillGround(grid, c, c + 6)
        return c + 7
    }

    /** Segmen Penamat: Tangga Kemenangan, Tiang Bendera & Tapak Istana */
    fun segFinalApproach(startCol: Int): Int {
        fillGround(grid, startCol, widthCols - 1)
        addEnemy(startCol + 4, 11, EnemyKind.KOOPA)
        addEnemy(startCol + 9, 11, EnemyKind.GOOMBA)
        placePipe(grid, startCol + 12, 3)
        addEnemy(startCol + 17, 11, EnemyKind.KOOPA)

        val stairsStart = (widthCols - 28).coerceAtLeast(startCol + 20)
        placeStairs(grid, stairsStart, 8, ascending = true)
        val flagCol = (stairsStart + 14).coerceAtMost(widthCols - 10)
        grid[11][flagCol] = TileType.HARD_BLOCK
        return flagCol
    }

    /**
     * Segmen Arena Bos: Checkpoint pra-bos + kotak kuasa Fire/Super + ruang arena rata 26 petak
     * lengkap dengan 2 pelantar sisi untuk mengelak peluru & mencari sudut pijak kepala bos.
     */
    fun segBossArena(
        startCol: Int,
        name: String,
        maxHp: Int,
        visualStyle: BossVisualStyle,
        primaryColorArgb: Long,
        accentColorArgb: Long,
        isBigBoss: Boolean = false,
        arenaWidth: Int = 26
    ): Pair<Int, MarioBossDef> {
        // 1. Pulau persiapan pra-bos (14 kolum) lengkap Checkpoint & Kotak Kuasa
        val prepEnd = startCol + 13
        fillGround(grid, startCol, prepEnd)
        val cpCol = startCol + 4
        checkpoints.add(cpCol)
        grid[8][cpCol + 4] = TileType.HARD_BLOCK
        grid[8][cpCol + 5] = TileType.QUESTION_POWER
        grid[8][cpCol + 6] = TileType.HARD_BLOCK
        addCoinArc(cpCol + 4, 6, 3)

        // 2. Arena Pertempuran Bos (rata penuh + 2 pelantar taktikal di kiri & kanan)
        val arenaStart = prepEnd + 1
        val safeW = arenaWidth.coerceIn(22, 30)
        val arenaEnd = arenaStart + safeW - 1
        fillGround(grid, arenaStart, arenaEnd + 4)

        // Pelantar kiri & kanan untuk elak serbuan & peluru bos
        placePlatform(grid, 8, arenaStart + 4, arenaStart + 8, TileType.HARD_BLOCK)
        placePlatform(grid, 8, arenaEnd - 8, arenaEnd - 4, TileType.HARD_BLOCK)
        addCoinRow(arenaStart + 5, arenaStart + 7, 6)
        addCoinRow(arenaEnd - 7, arenaEnd - 5, 6)

        val bossDef = MarioBossDef(
            name = name,
            arenaStartCol = arenaStart,
            arenaEndCol = arenaEnd,
            spawnCol = arenaEnd - 5,
            maxHp = maxHp,
            visualStyle = visualStyle,
            primaryColorArgb = primaryColorArgb,
            accentColorArgb = accentColorArgb,
            isBigBoss = isBigBoss
        )
        return (arenaEnd + 5) to bossDef
    }
}
