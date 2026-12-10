package com.muzrc.caturmy.mario

internal fun createEmptyGrid(cols: Int): Array<Array<TileType>> {
    return Array(MarioLevels.ROWS) { Array(cols) { TileType.EMPTY } }
}

internal fun fillGround(grid: Array<Array<TileType>>, fromCol: Int, toCol: Int) {
    val maxC = grid[0].size - 1
    for (c in fromCol.coerceAtLeast(0)..toCol.coerceAtMost(maxC)) {
        grid[MarioLevels.ROWS - 2][c] = TileType.GROUND
        grid[MarioLevels.ROWS - 1][c] = TileType.GROUND
    }
}

internal fun placePipe(grid: Array<Array<TileType>>, col: Int, heightTiles: Int) {
    val topRow = (MarioLevels.ROWS - 2 - heightTiles).coerceAtLeast(2)
    if (col + 1 >= grid[0].size) return
    grid[topRow][col] = TileType.PIPE_TL
    grid[topRow][col + 1] = TileType.PIPE_TR
    for (r in (topRow + 1) until (MarioLevels.ROWS - 2)) {
        grid[r][col] = TileType.PIPE_BL
        grid[r][col + 1] = TileType.PIPE_BR
    }
}

internal fun placeStairs(
    grid: Array<Array<TileType>>,
    startCol: Int,
    steps: Int,
    ascending: Boolean
) {
    for (i in 0 until steps) {
        val h = if (ascending) i + 1 else steps - i
        val c = startCol + i
        if (c !in 0 until grid[0].size) continue
        for (k in 1..h) {
            val r = MarioLevels.ROWS - 2 - k
            if (r >= 0) grid[r][c] = TileType.HARD_BLOCK
        }
    }
}

internal fun placePlatform(
    grid: Array<Array<TileType>>,
    row: Int,
    fromCol: Int,
    toCol: Int,
    tile: TileType = TileType.HARD_BLOCK
) {
    if (row !in 0 until MarioLevels.ROWS) return
    val maxC = grid[0].size - 1
    for (c in fromCol.coerceAtLeast(0)..toCol.coerceAtMost(maxC)) {
        grid[row][c] = tile
    }
}
