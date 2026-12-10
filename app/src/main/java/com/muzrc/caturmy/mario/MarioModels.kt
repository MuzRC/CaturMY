package com.muzrc.caturmy.mario

enum class MarioScreenMode {
    MENU,
    SELECT_LEVEL,
    SAVE_GAME,
    SETTINGS,
    PLAYING
}

enum class MarioPower(val code: String, val label: String) {
    SMALL("SMALL", "Mario Kecil"),
    SUPER("SUPER", "Super Mario"),
    FIRE("FIRE", "Fire Mario");

    companion object {
        fun fromCode(code: String?): MarioPower = entries.firstOrNull { it.code == code } ?: SMALL
    }
}

enum class MarioDifficulty(
    val code: String,
    val label: String,
    val shortLabel: String,
    val enemySpeedMult: Float,
    val timeMult: Float,
    val windMult: Float,
    val bossHpMult: Float
) {
    EASY("EASY", "Mudah", "MUDAH", 0.82f, 1.25f, 0.85f, 0.80f),
    MEDIUM("MEDIUM", "Sederhana", "MEDIUM", 1.00f, 1.00f, 1.00f, 1.00f),
    HARD("HARD", "Sukar", "SUKAR", 1.25f, 0.80f, 1.20f, 1.25f);

    fun next(): MarioDifficulty = when (this) {
        EASY -> MEDIUM
        MEDIUM -> HARD
        HARD -> EASY
    }

    companion object {
        fun fromCode(code: String?): MarioDifficulty = entries.firstOrNull { it.code == code } ?: MEDIUM
    }
}

enum class MarioBgmStyle {
    OVERWORLD,
    UNDERGROUND,
    CASTLE,
    GALAXY,
    BOSS_FINALE,
    OMEGA_BOSS,
    COSMIC_EMPEROR,
    MARATHON_BOSS
}

enum class MarioLevelTheme(val bgmStyle: MarioBgmStyle) {
    OVERWORLD(MarioBgmStyle.OVERWORLD),
    UNDERGROUND(MarioBgmStyle.UNDERGROUND),
    LAVA_CASTLE(MarioBgmStyle.CASTLE),
    SKY_CLOUD(MarioBgmStyle.OVERWORLD),
    DESERT_PYRAMID(MarioBgmStyle.OVERWORLD),
    SNOW_ICE(MarioBgmStyle.OVERWORLD),
    CRYSTAL_CAVERN(MarioBgmStyle.UNDERGROUND),
    FINAL_FORTRESS(MarioBgmStyle.CASTLE),
    JUNGLE_NIGHT(MarioBgmStyle.OVERWORLD),
    DEEP_OCEAN(MarioBgmStyle.UNDERGROUND),
    SPACE_STATION(MarioBgmStyle.GALAXY),
    DRAGON_FORTRESS(MarioBgmStyle.CASTLE),
    CYBER_CITY(MarioBgmStyle.GALAXY),
    CLOCKWORK_FACTORY(MarioBgmStyle.UNDERGROUND),
    ACID_SWAMP(MarioBgmStyle.UNDERGROUND),
    THUNDER_TOWER(MarioBgmStyle.CASTLE),
    SAKURA_GARDEN(MarioBgmStyle.OVERWORLD),
    GALAXY_CORE(MarioBgmStyle.GALAXY),
    BAMBOO_VALLEY(MarioBgmStyle.OVERWORLD),
    GOLDEN_TEMPLE(MarioBgmStyle.UNDERGROUND),
    CANDY_VILLAGE(MarioBgmStyle.OVERWORLD),
    GHOST_SHIP(MarioBgmStyle.UNDERGROUND),
    VOLCANO_PEAK(MarioBgmStyle.BOSS_FINALE),
    DIAMOND_ICE_CAVE(MarioBgmStyle.UNDERGROUND),
    TIME_ZERO_ZONE(MarioBgmStyle.GALAXY),
    GOLDEN_SKY_BRIDGE(MarioBgmStyle.BOSS_FINALE),
    SHADOW_THRONE(MarioBgmStyle.BOSS_FINALE),
    GLOW_MUSHROOM_GARDEN(MarioBgmStyle.OVERWORLD),
    DINO_FOSSIL_VALLEY(MarioBgmStyle.UNDERGROUND),
    CLOUD_RAIL_VIADUCT(MarioBgmStyle.OMEGA_BOSS),
    ATLANTIS_RUINS(MarioBgmStyle.UNDERGROUND),
    TESLA_LAB(MarioBgmStyle.GALAXY),
    ORIGAMI_WORLD(MarioBgmStyle.OVERWORLD),
    FLOATING_LIBRARY(MarioBgmStyle.GALAXY),
    AIRSHIP_ARMADA(MarioBgmStyle.OMEGA_BOSS),
    OMEGA_CITADEL(MarioBgmStyle.OMEGA_BOSS),
    SHINOBI_ROOFTOPS(MarioBgmStyle.OVERWORLD),
    MINE_RAIL_TUNNEL(MarioBgmStyle.UNDERGROUND),
    MIDNIGHT_CIRCUS(MarioBgmStyle.OVERWORLD),
    MAGNETIC_CITY(MarioBgmStyle.GALAXY),
    POLAR_AURORA_PEAKS(MarioBgmStyle.COSMIC_EMPEROR),
    TOY_BLOCK_TOWN(MarioBgmStyle.OVERWORLD),
    HOURGLASS_SANDSTORM(MarioBgmStyle.CASTLE),
    SOLAR_CORE_REACTOR(MarioBgmStyle.COSMIC_EMPEROR),
    COSMIC_EMPEROR_PALACE(MarioBgmStyle.COSMIC_EMPEROR),
    EMERALD_WATERFALL(MarioBgmStyle.OVERWORLD),
    STAINED_GLASS_CITY(MarioBgmStyle.UNDERGROUND),
    SUNSET_WINDMILL(MarioBgmStyle.OVERWORLD),
    GOLDEN_HIVE_CAVE(MarioBgmStyle.UNDERGROUND),
    ABYSS_SUBMARINE(MarioBgmStyle.MARATHON_BOSS),
    SKY_CORAL_REEF(MarioBgmStyle.GALAXY),
    ALCHEMY_FORTRESS(MarioBgmStyle.CASTLE),
    MAGMA_BRIDGE_EXPR(MarioBgmStyle.MARATHON_BOSS),
    ETERNAL_THRONE(MarioBgmStyle.MARATHON_BOSS)
}

data class MarioLevelPhysics(
    val gravityScale: Float = 1.0f,
    val frictionScale: Float = 1.0f,
    val windAccel: Float = 0f,
    val enemySpeedScale: Float = 1.0f,
    val timeLimitSeconds: Float = 300f,
    val badgeLabel: String = "Fizik Klasik"
)

enum class TileType {
    EMPTY,
    GROUND,
    BRICK,
    QUESTION_COIN,
    QUESTION_POWER,
    USED_BLOCK,
    HARD_BLOCK,
    PIPE_TL,
    PIPE_TR,
    PIPE_BL,
    PIPE_BR
}

data class MarioLevelDef(
    val index: Int, // 0..44 (World 1-1..1-9, 2-1..2-9, 3-1..3-9, 4-1..4-9, 5-1..5-9)
    val code: String,
    val title: String,
    val subtitle: String,
    val theme: MarioLevelTheme,
    val widthCols: Int,
    val heightRows: Int,
    val flagCol: Int,
    val tiles: List<List<TileType>>,
    val initialCoins: List<Pair<Int, Int>>,
    val initialEnemies: List<Triple<Int, Int, EnemyKind>>,
    val physics: MarioLevelPhysics = MarioLevelPhysics(),
    val checkpointCols: List<Int> = emptyList(),
    val boss: MarioBossDef? = null
)

enum class BossVisualStyle {
    SUBMARINE_MECH,
    ETERNAL_MONARCH,
    PYRAMID_GOLEM,
    LAVA_KING,
    CLOCKWORK_MECH,
    GALAXY_GUARDIAN,
    VOLCANO_TITAN,
    SHADOW_EMPEROR,
    TESLA_CORE,
    OMEGA_GENERAL,
    FROST_TITAN,
    COSMIC_EMPEROR
}

enum class BossActionState {
    PATROL,
    WINDUP_CHARGE,
    CHARGING,
    JUMPING,
    SHOOTING,
    DEFEATED
}

data class MarioBossDef(
    val name: String,
    val arenaStartCol: Int,
    val arenaEndCol: Int,
    val spawnCol: Int,
    val maxHp: Int,
    val visualStyle: BossVisualStyle = BossVisualStyle.SUBMARINE_MECH,
    val primaryColorArgb: Long = 0xFF00838F,
    val accentColorArgb: Long = 0xFFFFD54F,
    val isBigBoss: Boolean = false
)

data class MarioBossState(
    val def: MarioBossDef,
    val x: Float,
    val y: Float,
    val vx: Float = -2.6f,
    val vy: Float = 0f,
    val hp: Int,
    val maxHp: Int,
    val facingRight: Boolean = false,
    val activated: Boolean = false,
    val enraged: Boolean = false,
    val action: BossActionState = BossActionState.PATROL,
    val actionTimer: Float = 0f,
    val attackCooldown: Float = 1.6f,
    val hurtInvulnTimer: Float = 0f,
    val animPhase: Float = 0f,
    val defeatTimer: Float = 0f
) {
    val width: Float get() = if (def.isBigBoss) 2.20f else 1.85f
    val height: Float get() = if (def.isBigBoss) 2.35f else 1.95f
    val isDefeated: Boolean get() = hp <= 0
}

data class MarioBossProjectile(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float = 0.28f,
    val colorArgb: Long = 0xFFFF5252,
    val life: Float = 4.2f,
    val bounces: Boolean = false
)

enum class EnemyKind {
    GOOMBA,
    KOOPA
}

enum class EnemyState {
    WALKING,
    SQUASHED,
    SHELL_IDLE,
    SHELL_SLIDING
}

data class MarioEnemy(
    val id: Long,
    val kind: EnemyKind,
    val x: Float, // dalam unit tile
    val y: Float, // dalam unit tile (0 = atas skrin)
    val vx: Float,
    val vy: Float = 0f,
    val state: EnemyState = EnemyState.WALKING,
    val stateTimer: Float = 0f,
    val animPhase: Float = 0f,
    val alive: Boolean = true
)

enum class ItemKind {
    MUSHROOM,
    FIRE_FLOWER
}

data class MarioItem(
    val id: Long,
    val kind: ItemKind,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float = 0f,
    val emergeProgress: Float = 0f, // 0..1 keluar dari kotak ?
    val collected: Boolean = false
)

data class MarioFireball(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float = 2.6f
)

data class MarioCoin(
    val col: Int,
    val row: Int,
    val collected: Boolean = false
)

data class MarioParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val colorArgb: Long,
    val size: Float,
    val life: Float,
    val maxLife: Float,
    val isCoinPop: Boolean = false,
    val textPopup: String? = null,
    val noGravity: Boolean = false
)

data class MarioInput(
    val left: Boolean = false,
    val right: Boolean = false,
    val jumpHeld: Boolean = false,
    val runHeld: Boolean = false
)

data class MarioSaveData(
    val exists: Boolean = false,
    val levelIndex: Int = 0,
    val lives: Int = 3,
    val coins: Int = 0,
    val score: Int = 0,
    val power: MarioPower = MarioPower.SMALL,
    val playerX: Float = 2.5f,
    val playerY: Float = 9.0f,
    val timestamp: Long = 0L
)

data class MarioPlayerState(
    val x: Float = 2.5f,
    val y: Float = 10.0f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val facingRight: Boolean = true,
    val onGround: Boolean = false,
    val power: MarioPower = MarioPower.SMALL,
    val invulnTimer: Float = 0f,
    val walkPhase: Float = 0f,
    val isSkidding: Boolean = false,
    val isDead: Boolean = false,
    val deadTimer: Float = 0f,
    val reachedFlag: Boolean = false,
    val flagSlideTimer: Float = 0f
) {
    val width: Float get() = 0.74f
    val height: Float get() = if (power == MarioPower.SMALL) 0.92f else 1.62f
}

data class MarioUiState(
    val screenMode: MarioScreenMode = MarioScreenMode.MENU,
    val playerName: String = "Mario",
    val controlScale: Int = 1, // 0 = Kecil, 1 = Sederhana, 2 = Besar
    val bgmEnabled: Boolean = true,
    val difficulty: MarioDifficulty = MarioDifficulty.MEDIUM,
    val maxUnlockedLevel: Int = 0,
    val isDevSandbox: Boolean = false,
    val devGodMode: Boolean = false,
    val currentLevelIndex: Int = 0,
    val activeCheckpointCol: Int? = null,
    val levelDef: MarioLevelDef = MarioLevels.getLevel(0),
    val tiles: List<List<TileType>> = MarioLevels.getLevel(0).tiles,
    val player: MarioPlayerState = MarioPlayerState(),
    val enemies: List<MarioEnemy> = emptyList(),
    val bossState: MarioBossState? = null,
    val bossProjectiles: List<MarioBossProjectile> = emptyList(),
    val items: List<MarioItem> = emptyList(),
    val fireballs: List<MarioFireball> = emptyList(),
    val coins: List<MarioCoin> = emptyList(),
    val particles: List<MarioParticle> = emptyList(),
    val cameraX: Float = 0f,
    val score: Int = 0,
    val coinCount: Int = 0,
    val lives: Int = 3,
    val timeLeft: Float = 300f,
    val animTime: Float = 0f,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val isAllCleared: Boolean = false,
    val statusBanner: String? = null,
    val bannerTimer: Float = 0f,
    val saveNotice: String? = null,
    val savedGame: MarioSaveData = MarioSaveData(),
    val bestScores: List<Int> = List(MarioLevels.TOTAL_LEVELS) { 0 }
)
