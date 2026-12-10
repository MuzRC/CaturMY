package com.muzrc.caturmy.mario

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.muzrc.caturmy.audio.ChessSoundEngine
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.GameTypes
import com.muzrc.caturmy.data.MatchRecord
import com.muzrc.caturmy.mario.worlds.MarioWorldRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs
import kotlin.math.floor
import kotlin.random.Random

class MarioViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        // Fizik klasik NES Super Mario (dalam unit tile/saat)
        private const val GRAVITY = 38.0f
        private const val GRAVITY_HOLD_JUMP = 20.5f // Tahan butang A = lompatan lebih tinggi!
        private const val JUMP_VELOCITY = -13.6f
        private const val WALK_MAX_SPEED = 6.2f
        private const val RUN_MAX_SPEED = 9.4f
        private const val ACCEL_GROUND = 26.0f
        private const val ACCEL_AIR = 17.5f
        private const val FRICTION_GROUND = 22.0f
        private const val SKID_DECEL = 42.0f
        private const val MAX_FALL_SPEED = 17.5f
        private const val ENEMY_WALK_SPEED = 2.2f
        private const val SHELL_SLIDE_SPEED = 11.2f
        private const val FIREBALL_SPEED = 13.0f
        private const val SCORE_PER_EXTRA_LIFE = 10_000
    }

    private val prefs = AppPreferences(application)
    private val marioExtraPrefs = application.getSharedPreferences("caturmy_mario_extra", Context.MODE_PRIVATE)
    private val soundEngine = ChessSoundEngine(application)

    private var input = MarioInput()
    private var prevJumpHeld = false
    private var prevRunHeld = false
    private var fireballCooldown = 0f
    private var nextEntityId = 1L
    private var historySavedForRun = false
    private var devSelectedPower: MarioPower = MarioPower.SMALL

    private val _uiState = MutableStateFlow(MarioUiState())
    val uiState: StateFlow<MarioUiState> = _uiState.asStateFlow()

    init {
        reloadFromPrefs()
    }

    private fun reloadFromPrefs() {
        if (!marioExtraPrefs.getBoolean("mario_world_revamp_lock_v2", false)) {
            prefs.resetMarioUnlockedProgress()
            prefs.clearMarioSave()
            marioExtraPrefs.edit().putBoolean("mario_world_revamp_lock_v2", true).apply()
        }
        val s = prefs.loadSettings()
        val save = prefs.loadMarioSave()
        val bests = prefs.loadMarioBestScores(MarioLevels.TOTAL_LEVELS)
        val savedDifficulty = MarioDifficulty.fromCode(
            marioExtraPrefs.getString("mario_difficulty", MarioDifficulty.MEDIUM.code)
        )
        val maxUnlocked = prefs.loadMarioMaxUnlockedLevel()
        _uiState.update {
            it.copy(
                playerName = s.marioPlayerName,
                controlScale = s.marioControlScale,
                bgmEnabled = s.marioBgmEnabled,
                difficulty = savedDifficulty,
                maxUnlockedLevel = maxUnlocked,
                savedGame = save,
                bestScores = bests
            )
        }
    }

    // Main tema 8-bit SEKALI SAHAJA (mula game, muat save, respawn/ulang, atau masuk dunia baru)
    private fun playThemeOnceForCurrentLevel() {
        val cur = _uiState.value
        val s = prefs.loadSettings()
        val canPlay = cur.screenMode == MarioScreenMode.PLAYING &&
            !cur.isPaused &&
            !cur.isGameOver &&
            !cur.isAllCleared &&
            !cur.player.isDead &&
            !cur.player.reachedFlag &&
            s.soundEnabled &&
            s.marioBgmEnabled
        if (canPlay) {
            soundEngine.startMarioBgm(cur.levelDef.theme.bgmStyle, enabled = true)
        } else {
            soundEngine.stopMarioBgm()
        }
    }

    fun stopBgm() {
        soundEngine.stopMarioBgm()
    }

    fun isLevelUnlocked(levelIndex: Int): Boolean {
        return levelIndex <= _uiState.value.maxUnlockedLevel
    }

    // =========================================================================
    // NAVIGASI MENU DEPAN, SAVE GAME & TETAPAN
    // =========================================================================
    fun openMenu() {
        clearInput()
        stopBgm()
        reloadFromPrefs()
        _uiState.update {
            it.copy(
                screenMode = MarioScreenMode.MENU,
                isPaused = false,
                isDevSandbox = false,
                devGodMode = false,
                saveNotice = null
            )
        }
    }

    fun openSelectLevel() {
        clearInput()
        stopBgm()
        reloadFromPrefs()
        _uiState.update {
            it.copy(
                screenMode = MarioScreenMode.SELECT_LEVEL,
                isPaused = false,
                isDevSandbox = false,
                devGodMode = false,
                saveNotice = null
            )
        }
    }

    fun openSaveGameScreen() {
        clearInput()
        stopBgm()
        reloadFromPrefs()
        _uiState.update {
            it.copy(
                screenMode = MarioScreenMode.SAVE_GAME,
                isPaused = false,
                isDevSandbox = false,
                devGodMode = false,
                saveNotice = null
            )
        }
    }

    fun openSettingsScreen() {
        clearInput()
        stopBgm()
        reloadFromPrefs()
        _uiState.update {
            it.copy(
                screenMode = MarioScreenMode.SETTINGS,
                isPaused = false,
                isDevSandbox = false,
                devGodMode = false,
                saveNotice = null
            )
        }
    }

    fun startOrContinueFromMenu() {
        val save = prefs.loadMarioSave()
        if (save.exists) {
            loadSavedGame()
        } else {
            startFreshGame(levelIndex = 0)
        }
    }

    fun startFreshGame(levelIndex: Int) {
        val safeIdx = levelIndex.coerceIn(0, MarioLevels.allLevels.lastIndex)
        val maxUnlocked = prefs.loadMarioMaxUnlockedLevel()
        if (safeIdx > maxUnlocked) {
            val s = prefs.loadSettings()
            soundEngine.playMarioLocked(s.soundEnabled, s.vibrationEnabled)
            val prevCode = MarioLevels.getLevel((safeIdx - 1).coerceAtLeast(0)).code
            val targetCode = MarioLevels.getLevel(safeIdx).code
            _uiState.update {
                it.copy(
                    maxUnlockedLevel = maxUnlocked,
                    saveNotice = "World $targetCode masih terkunci! Tamatkan World $prevCode dahulu."
                )
            }
            return
        }

        clearInput()
        historySavedForRun = false
        loadLevelInternal(
            levelIndex = safeIdx,
            lives = 3,
            coins = 0,
            score = 0,
            power = MarioPower.SMALL,
            spawnX = 2.5f,
            spawnY = 10.0f,
            activeCheckpointCol = null
        )
        _uiState.update {
            it.copy(
                screenMode = MarioScreenMode.PLAYING,
                isPaused = false,
                isGameOver = false,
                isAllCleared = false,
                isDevSandbox = false,
                devGodMode = false,
                maxUnlockedLevel = maxUnlocked
            )
        }
        playThemeOnceForCurrentLevel()
    }

    // =========================================================================
    // MOD UJIAN SANDBOX (MENU RAHSIA DEV - TIADA KESAN PADA KEMAJUAN SEBENAR)
    // =========================================================================
    fun startDevTestLevel(
        levelIndex: Int,
        startPower: MarioPower = devSelectedPower,
        godMode: Boolean = _uiState.value.devGodMode
    ) {
        val safeIdx = levelIndex.coerceIn(0, MarioLevels.allLevels.lastIndex)
        val def = MarioLevels.getLevel(safeIdx)
        devSelectedPower = startPower
        clearInput()
        historySavedForRun = true
        loadLevelInternal(
            levelIndex = safeIdx,
            lives = 99,
            coins = 0,
            score = 0,
            power = startPower,
            spawnX = 2.5f,
            spawnY = 10.0f,
            activeCheckpointCol = null,
            customBanner = "MOD UJIAN • WORLD ${def.code} • ${def.title.uppercase()}"
        )
        _uiState.update {
            it.copy(
                screenMode = MarioScreenMode.PLAYING,
                isPaused = false,
                isGameOver = false,
                isAllCleared = false,
                isDevSandbox = true,
                devGodMode = godMode
            )
        }
        playThemeOnceForCurrentLevel()
    }

    fun jumpToDevCheckpoint(checkpointCol: Int?) {
        val cur = _uiState.value
        if (!cur.isDevSandbox) return
        val def = cur.levelDef
        val validCp = checkpointCol?.takeIf { it in def.checkpointCols }
        val cpNum = if (validCp != null) def.checkpointCols.indexOf(validCp) + 1 else 0
        clearInput()
        loadLevelInternal(
            levelIndex = cur.currentLevelIndex,
            lives = 99,
            coins = cur.coinCount,
            score = cur.score,
            power = cur.player.power,
            spawnX = validCp?.toFloat() ?: 2.5f,
            spawnY = 10.0f,
            activeCheckpointCol = validCp,
            customBanner = if (validCp != null) {
                "MOD UJIAN • CHECKPOINT $cpNum/${def.checkpointCols.size} (WORLD ${def.code})"
            } else {
                "MOD UJIAN • MULA WORLD ${def.code}"
            }
        )
        _uiState.update {
            it.copy(
                isPaused = false,
                isGameOver = false,
                isAllCleared = false,
                saveNotice = null
            )
        }
    }

    fun jumpToDevBossArena() {
        val cur = _uiState.value
        val bossDef = cur.levelDef.boss ?: return
        if (!cur.isDevSandbox) return
        val def = cur.levelDef
        val preBossCp = def.checkpointCols.lastOrNull { it < bossDef.arenaStartCol }
        val spawnX = preBossCp?.toFloat() ?: (bossDef.arenaStartCol - 5).coerceAtLeast(2).toFloat()
        clearInput()
        loadLevelInternal(
            levelIndex = cur.currentLevelIndex,
            lives = 99,
            coins = cur.coinCount,
            score = cur.score,
            power = cur.player.power,
            spawnX = spawnX,
            spawnY = 10.0f,
            activeCheckpointCol = preBossCp,
            customBanner = "MOD UJIAN • ARENA BOS (${bossDef.name.uppercase()})"
        )
        _uiState.update {
            it.copy(
                isPaused = false,
                isGameOver = false,
                isAllCleared = false,
                saveNotice = null
            )
        }
    }

    fun restartCurrentLevel() {
        val cur = _uiState.value
        if (cur.isDevSandbox) {
            startDevTestLevel(
                levelIndex = cur.currentLevelIndex,
                startPower = devSelectedPower,
                godMode = cur.devGodMode
            )
        } else {
            startFreshGame(if (cur.isAllCleared) 0 else cur.currentLevelIndex)
        }
    }

    fun setDevGodMode(enabled: Boolean) {
        val cur = _uiState.value
        if (!cur.isDevSandbox) return
        _uiState.update { it.copy(devGodMode = enabled) }
    }

    fun setDevPower(power: MarioPower) {
        val cur = _uiState.value
        if (!cur.isDevSandbox) return
        devSelectedPower = power
        val p = cur.player
        val oldH = p.height
        val newH = if (power == MarioPower.SMALL) 0.92f else 1.62f
        val adjustedY = (p.y - (newH - oldH)).coerceAtLeast(0.5f)
        _uiState.update {
            it.copy(
                player = p.copy(power = power, y = adjustedY)
            )
        }
    }

    fun loadSavedGame() {
        val save = prefs.loadMarioSave()
        if (!save.exists) {
            startFreshGame(0)
            return
        }
        val currentMaxUnlocked = prefs.loadMarioMaxUnlockedLevel()
        val safeIdx = save.levelIndex.coerceIn(0, currentMaxUnlocked.coerceAtMost(MarioLevels.allLevels.lastIndex))
        val def = MarioLevels.getLevel(safeIdx)
        val syncedUnlocked = currentMaxUnlocked
        val spawnX = save.playerX.coerceAtLeast(2.0f)
        val restoredCp = def.checkpointCols.lastOrNull { it <= spawnX.toInt() }
        clearInput()
        historySavedForRun = false
        loadLevelInternal(
            levelIndex = safeIdx,
            lives = save.lives.coerceAtLeast(1),
            coins = save.coins.coerceAtLeast(0),
            score = save.score.coerceAtLeast(0),
            power = save.power,
            spawnX = spawnX,
            spawnY = save.playerY.coerceIn(1.0f, 10.2f),
            activeCheckpointCol = restoredCp
        )
        _uiState.update {
            it.copy(
                screenMode = MarioScreenMode.PLAYING,
                isPaused = false,
                isGameOver = false,
                isAllCleared = false,
                isDevSandbox = false,
                devGodMode = false,
                maxUnlockedLevel = syncedUnlocked,
                statusBanner = "SIMPANAN DIMUAT • WORLD ${def.code}",
                bannerTimer = 1.6f
            )
        }
        playThemeOnceForCurrentLevel()
    }

    fun saveCurrentProgress() {
        val cur = _uiState.value
        if (cur.isGameOver) return
        if (cur.isDevSandbox) {
            _uiState.update {
                it.copy(saveNotice = "Simpanan dimatikan dalam Mod Ujian (Sandbox).")
            }
            return
        }
        val data = MarioSaveData(
            exists = true,
            levelIndex = cur.currentLevelIndex,
            lives = cur.lives.coerceAtLeast(1),
            coins = cur.coinCount,
            score = cur.score,
            power = cur.player.power,
            playerX = cur.player.x.coerceIn(2.0f, (cur.levelDef.flagCol - 3).toFloat()),
            playerY = cur.player.y.coerceIn(1.0f, 10.0f),
            timestamp = System.currentTimeMillis()
        )
        prefs.saveMarioSave(data)
        prefs.updateMarioBestScore(cur.currentLevelIndex, cur.score)
        _uiState.update {
            it.copy(
                savedGame = data,
                bestScores = prefs.loadMarioBestScores(MarioLevels.TOTAL_LEVELS),
                saveNotice = "Permainan berjaya disimpan! (World ${cur.levelDef.code} • Skor ${cur.score})"
            )
        }
    }

    fun resetSavedGame() {
        prefs.clearMarioSave()
        _uiState.update {
            it.copy(
                savedGame = MarioSaveData(exists = false),
                saveNotice = "Simpanan telah dipadam. Tahap terbuka kekal disimpan."
            )
        }
    }

    fun resetUnlockedProgress() {
        stopBgm()
        prefs.resetMarioUnlockedProgress()
        _uiState.update {
            it.copy(
                maxUnlockedLevel = 0,
                savedGame = MarioSaveData(exists = false),
                saveNotice = "Kemajuan tahap telah ditetapkan semula ke World 1-1."
            )
        }
    }

    fun saveMarioSettings(
        playerName: String,
        controlScale: Int,
        bgmEnabled: Boolean = _uiState.value.bgmEnabled
    ) {
        prefs.saveMarioOptions(playerName, controlScale, bgmEnabled)
        val s = prefs.loadSettings()
        _uiState.update {
            it.copy(
                playerName = s.marioPlayerName,
                controlScale = s.marioControlScale,
                bgmEnabled = s.marioBgmEnabled
            )
        }
        if (!s.marioBgmEnabled || !s.soundEnabled) {
            stopBgm()
        }
    }

    fun setBgmEnabled(enabled: Boolean) {
        val s = prefs.loadSettings()
        prefs.saveMarioOptions(s.marioPlayerName, s.marioControlScale, enabled)
        _uiState.update { it.copy(bgmEnabled = enabled) }
        if (!enabled) {
            stopBgm()
        }
    }

    fun cycleDifficulty() {
        setDifficulty(_uiState.value.difficulty.next())
    }

    fun setDifficulty(difficulty: MarioDifficulty) {
        marioExtraPrefs.edit().putString("mario_difficulty", difficulty.code).apply()
        val cur = _uiState.value
        val oldDiff = cur.difficulty
        if (oldDiff == difficulty) return

        if (cur.screenMode == MarioScreenMode.PLAYING && !cur.isGameOver && !cur.isAllCleared) {
            val baseEnemySpeed = ENEMY_WALK_SPEED * cur.levelDef.physics.enemySpeedScale * difficulty.enemySpeedMult
            val adjustedEnemies = cur.enemies.map { e ->
                if (e.state == EnemyState.WALKING) {
                    val dir = if (e.vx >= 0f) 1f else -1f
                    e.copy(vx = dir * baseEnemySpeed)
                } else {
                    e
                }
            }
            val maxTimeForDiff = cur.levelDef.physics.timeLimitSeconds * difficulty.timeMult
            val scaledTime = if (oldDiff.timeMult > 0f) {
                (cur.timeLeft * (difficulty.timeMult / oldDiff.timeMult)).coerceIn(15f, maxTimeForDiff)
            } else {
                maxTimeForDiff
            }
            val adjustedBoss = cur.bossState?.let { MarioBossEngine.rescaleForDifficulty(it, difficulty) }
            _uiState.update {
                it.copy(
                    difficulty = difficulty,
                    enemies = adjustedEnemies,
                    bossState = adjustedBoss,
                    timeLeft = scaledTime,
                    statusBanner = "KESUKARAN: ${difficulty.label.uppercase()}",
                    bannerTimer = 1.3f
                )
            }
        } else {
            _uiState.update { it.copy(difficulty = difficulty) }
        }
    }

    fun togglePause() {
        val cur = _uiState.value
        if (cur.screenMode != MarioScreenMode.PLAYING || cur.isGameOver || cur.isAllCleared) return
        val nextPaused = !cur.isPaused
        if (nextPaused) {
            clearInput()
            stopBgm()
        }
        _uiState.update { it.copy(isPaused = nextPaused, saveNotice = null) }
    }

    fun setInput(update: (MarioInput) -> MarioInput) {
        input = update(input)
    }

    fun clearInput() {
        input = MarioInput()
        prevJumpHeld = false
        prevRunHeld = false
    }

    private fun loadLevelInternal(
        levelIndex: Int,
        lives: Int,
        coins: Int,
        score: Int,
        power: MarioPower,
        spawnX: Float,
        spawnY: Float,
        activeCheckpointCol: Int? = null,
        customBanner: String? = null
    ) {
        val def = MarioLevels.getLevel(levelIndex)
        val diff = _uiState.value.difficulty
        val enemySpeed = ENEMY_WALK_SPEED * def.physics.enemySpeedScale * diff.enemySpeedMult
        val safeSpawnCol = spawnX.toInt()
        val enemies = def.initialEnemies
            .filter { (c, _, _) ->
                if (activeCheckpointCol != null) {
                    c >= activeCheckpointCol - 6 && c !in (safeSpawnCol - 2)..(safeSpawnCol + 4)
                } else {
                    true
                }
            }
            .map { (c, r, kind) ->
                MarioEnemy(
                    id = nextEntityId++,
                    kind = kind,
                    x = c.toFloat(),
                    y = r.toFloat(),
                    vx = -enemySpeed
                )
            }
        val coinList = def.initialCoins.map { (c, r) -> MarioCoin(c, r, false) }
        val playerH = if (power == MarioPower.SMALL) 0.92f else 1.62f
        val safeY = minOf(spawnY, (MarioLevels.ROWS - 2).toFloat() - playerH)
        val defaultBanner = if (def.physics.badgeLabel != "Fizik Klasik") {
            "WORLD ${def.code} • ${def.title.uppercase()} (${def.physics.badgeLabel.uppercase()})"
        } else {
            "WORLD ${def.code} • ${def.title.uppercase()}"
        }

        _uiState.update { state ->
            state.copy(
                currentLevelIndex = def.index,
                activeCheckpointCol = activeCheckpointCol,
                levelDef = def,
                tiles = def.tiles,
                player = MarioPlayerState(
                    x = spawnX,
                    y = safeY,
                    power = power,
                    onGround = false,
                    invulnTimer = if (activeCheckpointCol != null) 1.5f else 0f
                ),
                enemies = enemies,
                bossState = def.boss?.let { MarioBossEngine.createInitialState(it, diff) },
                bossProjectiles = emptyList(),
                items = emptyList(),
                fireballs = emptyList(),
                coins = coinList,
                particles = emptyList(),
                cameraX = (spawnX - 4f).coerceIn(0f, (def.widthCols - 16).coerceAtLeast(0).toFloat()),
                score = score,
                coinCount = coins,
                lives = lives,
                timeLeft = (def.physics.timeLimitSeconds * diff.timeMult).coerceAtLeast(60f),
                statusBanner = customBanner ?: defaultBanner,
                bannerTimer = 2.0f,
                saveNotice = null
            )
        }
    }

    // =========================================================================
    // GELUNG SIMULASI 60FPS DIOPTIMUMKAN + CHECKPOINT + FIZIK KHAS DUNIA
    // =========================================================================
    fun stepFrame(dtRaw: Float) {
        val cur = _uiState.value
        if (cur.screenMode != MarioScreenMode.PLAYING || cur.isPaused || cur.isGameOver || cur.isAllCleared) {
            return
        }

        val dt = dtRaw.coerceIn(0.001f, 0.036f)
        val settings = prefs.loadSettings()
        val sfx = settings.soundEnabled
        val vib = settings.vibrationEnabled
        val phys = cur.levelDef.physics
        val diff = cur.difficulty

        val nextAnimTime = cur.animTime + dt
        val nextBannerTimer = (cur.bannerTimer - dt).coerceAtLeast(0f)
        val nextBanner = if (nextBannerTimer <= 0f) null else cur.statusBanner
        fireballCooldown = (fireballCooldown - dt).coerceAtLeast(0f)

        // Optimasi 60 FPS: tiada salinan grid tiles pada bingkai biasa; cuma salin 1 baris bila blok diubah
        var activeTiles: List<List<TileType>> = cur.tiles
        var tilesMutated = false
        fun setTile(row: Int, col: Int, value: TileType) {
            if (row !in activeTiles.indices || col !in activeTiles[row].indices) return
            val outer = if (tilesMutated) {
                @Suppress("UNCHECKED_CAST")
                activeTiles as MutableList<List<TileType>>
            } else {
                activeTiles.toMutableList().also {
                    activeTiles = it
                    tilesMutated = true
                }
            }
            val updatedRow = outer[row].toMutableList()
            updatedRow[col] = value
            outer[row] = updatedRow
        }

        val newParticles = updateParticles(cur.particles, dt).toMutableList()
        var score = cur.score
        var coinCount = cur.coinCount
        var lives = cur.lives
        var p = cur.player

        fun addScore(delta: Int) {
            if (delta <= 0) return
            val prevMilestone = score / SCORE_PER_EXTRA_LIFE
            score += delta
            val nextMilestone = score / SCORE_PER_EXTRA_LIFE
            val extraLives = nextMilestone - prevMilestone
            if (extraLives > 0) {
                if (!cur.isDevSandbox) lives += extraLives
                soundEngine.playMario1Up(sfx, vib)
                newParticles.add(
                    MarioParticle(
                        x = p.x + 0.3f,
                        y = p.y - 0.5f,
                        vx = 0f,
                        vy = -2.0f,
                        colorArgb = 0xFF69F0AE,
                        size = 0.25f,
                        life = 1.1f,
                        maxLife = 1.1f,
                        textPopup = if (extraLives == 1) "1-UP!" else "+$extraLives NYAWA!"
                    )
                )
            }
        }

        fun addCoins(n: Int) {
            coinCount += n
        }

        // 1. Jika Mario sedang animasi mati
        if (p.isDead) {
            val nextDeadTimer = p.deadTimer + dt
            val ny = p.y + p.vy * dt
            val nvy = p.vy + GRAVITY * dt
            p = p.copy(y = ny, vy = nvy, deadTimer = nextDeadTimer)

            if (nextDeadTimer >= 1.55f) {
                val cp = cur.activeCheckpointCol
                val respawnX = cp?.toFloat() ?: 2.5f

                if (cur.isDevSandbox) {
                    loadLevelInternal(
                        levelIndex = cur.currentLevelIndex,
                        lives = 99,
                        coins = coinCount,
                        score = score,
                        power = devSelectedPower,
                        spawnX = respawnX,
                        spawnY = 10.0f,
                        activeCheckpointCol = cp,
                        customBanner = if (cp != null) {
                            "MOD UJIAN • CHECKPOINT (WORLD ${cur.levelDef.code})"
                        } else {
                            "MOD UJIAN • ULANG WORLD ${cur.levelDef.code}"
                        }
                    )
                    playThemeOnceForCurrentLevel()
                } else if (lives > 1) {
                    loadLevelInternal(
                        levelIndex = cur.currentLevelIndex,
                        lives = lives - 1,
                        coins = coinCount,
                        score = score,
                        power = MarioPower.SMALL,
                        spawnX = respawnX,
                        spawnY = 10.0f,
                        activeCheckpointCol = cp,
                        customBanner = if (cp != null) "SAMBUNG CHECKPOINT • WORLD ${cur.levelDef.code}" else null
                    )
                    playThemeOnceForCurrentLevel()
                } else {
                    stopBgm()
                    prefs.updateMarioBestScore(cur.currentLevelIndex, score)
                    saveRunToHistory(cur.playerName, score, cur.levelDef.code, clearedAll = false)
                    _uiState.update {
                        it.copy(
                            lives = 0,
                            isGameOver = true,
                            bestScores = prefs.loadMarioBestScores(MarioLevels.TOTAL_LEVELS),
                            statusBanner = "GAME OVER • SKOR $score",
                            bannerTimer = 5f
                        )
                    }
                }
                return
            }

            _uiState.update {
                it.copy(
                    player = p,
                    particles = newParticles,
                    animTime = nextAnimTime
                )
            }
            return
        }

        // 2. Jika Mario sudah capai Tiang Bendera (gelongsor turun & masuk dunia baru!)
        if (p.reachedFlag) {
            val slideTimer = p.flagSlideTimer + dt
            val floorY = (MarioLevels.ROWS - 2).toFloat() - p.height
            val nextY = (p.y + 5.8f * dt).coerceAtMost(floorY)
            val nextX = if (nextY >= floorY) (p.x + 3.4f * dt).coerceAtMost(cur.levelDef.flagCol + 4.5f) else p.x
            p = p.copy(
                x = nextX,
                y = nextY,
                walkPhase = p.walkPhase + dt * 11f,
                flagSlideTimer = slideTimer
            )

            if (slideTimer >= 2.2f) {
                val nextLevel = cur.currentLevelIndex + 1
                if (cur.isDevSandbox) {
                    if (nextLevel < MarioLevels.allLevels.size) {
                        val nextDef = MarioLevels.getLevel(nextLevel)
                        loadLevelInternal(
                            levelIndex = nextLevel,
                            lives = 99,
                            coins = coinCount,
                            score = score,
                            power = p.power,
                            spawnX = 2.5f,
                            spawnY = 10.0f,
                            activeCheckpointCol = null,
                            customBanner = "MOD UJIAN • WORLD ${nextDef.code} • ${nextDef.title.uppercase()}"
                        )
                        playThemeOnceForCurrentLevel()
                    } else {
                        stopBgm()
                        _uiState.update {
                            it.copy(
                                score = score,
                                isAllCleared = true,
                                statusBanner = "MOD UJIAN TAMAT! (KEMAJUAN ASAL SELAMAT)",
                                bannerTimer = 6f
                            )
                        }
                    }
                    return
                }

                prefs.updateMarioBestScore(cur.currentLevelIndex, score)
                if (nextLevel < MarioLevels.allLevels.size) {
                    val prevUnlocked = prefs.loadMarioMaxUnlockedLevel()
                    val updatedMaxUnlocked = prefs.unlockMarioLevel(nextLevel)
                    val newlyUnlocked = updatedMaxUnlocked > prevUnlocked
                    val nextDef = MarioLevels.getLevel(nextLevel)

                    val autoSave = MarioSaveData(
                        exists = true,
                        levelIndex = nextLevel,
                        lives = lives,
                        coins = coinCount,
                        score = score,
                        power = p.power,
                        playerX = 2.5f,
                        playerY = 10.0f,
                        timestamp = System.currentTimeMillis()
                    )
                    prefs.saveMarioSave(autoSave)
                    loadLevelInternal(
                        levelIndex = nextLevel,
                        lives = lives,
                        coins = coinCount,
                        score = score,
                        power = p.power,
                        spawnX = 2.5f,
                        spawnY = 10.0f,
                        activeCheckpointCol = null,
                        customBanner = if (newlyUnlocked) {
                            "WORLD ${nextDef.code} TERBUKA! • ${nextDef.title.uppercase()}"
                        } else {
                            null
                        }
                    )
                    _uiState.update {
                        it.copy(
                            savedGame = autoSave,
                            maxUnlockedLevel = updatedMaxUnlocked,
                            bestScores = prefs.loadMarioBestScores(MarioLevels.TOTAL_LEVELS)
                        )
                    }
                    playThemeOnceForCurrentLevel()
                } else {
                    stopBgm()
                    saveRunToHistory(cur.playerName, score, "${cur.levelDef.code} (TAMAT)", clearedAll = true)
                    _uiState.update {
                        it.copy(
                            score = score,
                            isAllCleared = true,
                            bestScores = prefs.loadMarioBestScores(MarioLevels.TOTAL_LEVELS),
                            statusBanner = "TAHNIAH! SEMUA ${MarioLevels.TOTAL_LEVELS} TAHAP TAMAT!",
                            bannerTimer = 6f
                        )
                    }
                }
                return
            }

            _uiState.update {
                it.copy(
                    player = p,
                    particles = newParticles,
                    animTime = nextAnimTime,
                    statusBanner = nextBanner,
                    bannerTimer = nextBannerTimer
                )
            }
            return
        }

        // 3. Pemasa Tahap
        val nextTimeLeft = (cur.timeLeft - dt).coerceAtLeast(0f)
        if (nextTimeLeft <= 0f) {
            stopBgm()
            soundEngine.playMarioHurt(sfx, vib)
            _uiState.update {
                it.copy(
                    timeLeft = 0f,
                    player = p.copy(isDead = true, vy = -11.5f, deadTimer = 0f),
                    statusBanner = "MASA TAMAT!",
                    bannerTimer = 1.5f
                )
            }
            return
        }

        // Kesan zarah persekitaran halus ikut tema dunia
        spawnAmbientParticles(cur.levelDef.theme, phys, cur.cameraX, newParticles)

        // 4. Kawalan & Fizik Klasik + Fizik Khas Dunia
        val justPressedJump = input.jumpHeld && !prevJumpHeld
        val justPressedRun = input.runHeld && !prevRunHeld
        prevJumpHeld = input.jumpHeld
        prevRunHeld = input.runHeld

        var vx = p.vx
        var vy = p.vy
        var facingRight = p.facingRight
        var isSkidding = false
        val maxSpeed = if (input.runHeld) RUN_MAX_SPEED else WALK_MAX_SPEED
        val moveDir = (if (input.right) 1f else 0f) - (if (input.left) 1f else 0f)

        val groundAccelEff = ACCEL_GROUND * (0.45f + 0.55f * phys.frictionScale)
        val groundFricEff = FRICTION_GROUND * phys.frictionScale
        val skidDecelEff = SKID_DECEL * (0.35f + 0.65f * phys.frictionScale)

        if (moveDir != 0f) {
            val reversing = (moveDir > 0f && vx < -1.2f) || (moveDir < 0f && vx > 1.2f)
            if (reversing && p.onGround) {
                isSkidding = true
                vx += moveDir * skidDecelEff * dt
                if (Random.nextFloat() < 0.45f) {
                    newParticles.add(
                        MarioParticle(
                            x = p.x + p.width / 2f,
                            y = p.y + p.height - 0.08f,
                            vx = -moveDir * 1.4f,
                            vy = -1.2f,
                            colorArgb = MarioWorldRegistry.findPack(cur.levelDef.theme)?.skidDustColor(cur.levelDef.theme) ?: 0xFFE0E0E0,
                            size = 0.15f,
                            life = 0.25f,
                            maxLife = 0.25f
                        )
                    )
                }
            } else {
                val acc = if (p.onGround) groundAccelEff else ACCEL_AIR
                vx += moveDir * acc * dt
            }
            vx = vx.coerceIn(-maxSpeed, maxSpeed)
            facingRight = moveDir > 0f
        } else {
            val dec = if (p.onGround) groundFricEff else 6.0f
            if (abs(vx) <= dec * dt) vx = 0f else vx -= (if (vx > 0f) 1f else -1f) * dec * dt
        }

        if (phys.windAccel != 0f) {
            val windFactor = when {
                !p.onGround -> 0.85f
                moveDir != 0f || abs(vx) > 0.35f -> 0.38f
                else -> 0f
            }
            if (windFactor > 0f) {
                vx = (vx + (phys.windAccel * diff.windMult) * windFactor * dt).coerceIn(-maxSpeed, maxSpeed)
            }
        }

        if (justPressedJump && p.onGround) {
            vy = JUMP_VELOCITY - (abs(vx) * 0.14f)
            soundEngine.playMarioJump(sfx, vib)
        }

        val fireballs = cur.fireballs.toMutableList()
        if (justPressedRun && p.power == MarioPower.FIRE && fireballCooldown <= 0f && fireballs.size < 2) {
            fireballCooldown = 0.28f
            val dir = if (facingRight) 1f else -1f
            fireballs.add(
                MarioFireball(
                    id = nextEntityId++,
                    x = p.x + (if (facingRight) p.width + 0.1f else -0.25f),
                    y = p.y + p.height * 0.45f,
                    vx = dir * FIREBALL_SPEED,
                    vy = 2.5f
                )
            )
            soundEngine.playMarioFireball(sfx, vib)
        }

        val activeGravity = (if (vy < 0f && input.jumpHeld) GRAVITY_HOLD_JUMP else GRAVITY) * phys.gravityScale
        val maxFallEff = MAX_FALL_SPEED * (0.78f + 0.22f * phys.gravityScale)
        vy = (vy + activeGravity * dt).coerceAtMost(maxFallEff)

        var nx = (p.x + vx * dt).coerceAtLeast(0.2f)
        val activeBoss = cur.bossState
        if (activeBoss != null && !activeBoss.isDefeated) {
            val barrierLimit = activeBoss.def.arenaEndCol.toFloat() - p.width - 0.08f
            if (nx > barrierLimit) {
                nx = barrierLimit
                if (vx > 0f) vx = 0f
            }
            if (activeBoss.activated) {
                val leftWall = activeBoss.def.arenaStartCol.toFloat() + 0.05f
                if (nx < leftWall) {
                    nx = leftWall
                    if (vx < 0f) vx = 0f
                }
            }
        }
        if (vx > 0f) {
            val rightCol = floor(nx + p.width).toInt()
            val topRow = floor(p.y + 0.08f).toInt()
            val botRow = floor(p.y + p.height - 0.08f).toInt()
            if (anySolidInCol(activeTiles, rightCol, topRow, botRow)) {
                nx = rightCol.toFloat() - p.width - 0.002f
                vx = 0f
            }
        } else if (vx < 0f) {
            val leftCol = floor(nx).toInt()
            val topRow = floor(p.y + 0.08f).toInt()
            val botRow = floor(p.y + p.height - 0.08f).toInt()
            if (anySolidInCol(activeTiles, leftCol, topRow, botRow)) {
                nx = (leftCol + 1).toFloat() + 0.002f
                vx = 0f
            }
        }

        var ny = p.y + vy * dt
        var onGround = false
        val newItems = cur.items.toMutableList()

        if (vy > 0f) {
            val botRow = floor(ny + p.height).toInt()
            val leftCol = floor(nx + 0.08f).toInt()
            val rightCol = floor(nx + p.width - 0.08f).toInt()
            if (anySolidInRow(activeTiles, botRow, leftCol, rightCol)) {
                ny = botRow.toFloat() - p.height - 0.002f
                vy = 0f
                onGround = true
            }
        } else if (vy < 0f) {
            val topRow = floor(ny).toInt()
            val leftCol = floor(nx + 0.12f).toInt()
            val rightCol = floor(nx + p.width - 0.12f).toInt()
            if (anySolidInRow(activeTiles, topRow, leftCol, rightCol)) {
                val hitCol = floor(nx + p.width / 2f).toInt().coerceIn(leftCol, rightCol)
                val targetCol = if (isSolidTile(activeTiles, topRow, hitCol)) hitCol else {
                    if (isSolidTile(activeTiles, topRow, leftCol)) leftCol else rightCol
                }
                val hitTile = getTile(activeTiles, topRow, targetCol)
                ny = (topRow + 1).toFloat() + 0.004f
                vy = 1.2f

                when (hitTile) {
                    TileType.QUESTION_COIN -> {
                        setTile(topRow, targetCol, TileType.USED_BLOCK)
                        addScore(200)
                        addCoins(1)
                        soundEngine.playMarioCoin(sfx, vib)
                        newParticles.add(
                            MarioParticle(
                                x = targetCol + 0.5f,
                                y = topRow - 0.2f,
                                vx = 0f,
                                vy = -8.5f,
                                colorArgb = 0xFFFFD54F,
                                size = 0.34f,
                                life = 0.45f,
                                maxLife = 0.45f,
                                isCoinPop = true
                            )
                        )
                    }
                    TileType.QUESTION_POWER -> {
                        setTile(topRow, targetCol, TileType.USED_BLOCK)
                        val spawnKind = if (p.power == MarioPower.SMALL) ItemKind.MUSHROOM else ItemKind.FIRE_FLOWER
                        newItems.add(
                            MarioItem(
                                id = nextEntityId++,
                                kind = spawnKind,
                                x = targetCol + 0.1f,
                                y = (topRow - 1).toFloat(),
                                vx = if (spawnKind == ItemKind.MUSHROOM) 2.7f else 0f,
                                emergeProgress = 0f
                            )
                        )
                        soundEngine.playMarioPowerUp(sfx, vib)
                    }
                    TileType.BRICK -> {
                        if (p.power != MarioPower.SMALL) {
                            setTile(topRow, targetCol, TileType.EMPTY)
                            addScore(50)
                            soundEngine.playMarioBrickBreak(sfx, vib)
                            spawnBrickShards(targetCol + 0.5f, topRow + 0.5f, cur.levelDef.theme, newParticles)
                        } else {
                            soundEngine.playMove(sfx, vib)
                        }
                    }
                    else -> Unit
                }
            }
        }

        // Jatuh ke dalam jurang / lava -> mati
        if (ny > MarioLevels.ROWS + 0.6f) {
            stopBgm()
            soundEngine.playMarioHurt(sfx, vib)
            _uiState.update {
                it.copy(
                    player = p.copy(x = nx, y = MarioLevels.ROWS.toFloat(), isDead = true, vy = -12.5f, deadTimer = 0f),
                    particles = newParticles,
                    animTime = nextAnimTime
                )
            }
            return
        }

        val nextWalkPhase = if (onGround && abs(vx) > 0.3f) p.walkPhase + dt * (abs(vx) * 2.1f) else p.walkPhase
        p = p.copy(
            x = nx,
            y = ny,
            vx = vx,
            vy = vy,
            facingRight = facingRight,
            onGround = onGround,
            invulnTimer = (p.invulnTimer - dt).coerceAtLeast(0f),
            walkPhase = nextWalkPhase,
            isSkidding = isSkidding
        )

        // 5. Kutip Syiling Terapung (Optimasi 60 FPS: tiada salinan senarai jika tiada syiling dikutip)
        var anyCoinHit = false
        for (i in cur.coins.indices) {
            val c = cur.coins[i]
            if (!c.collected &&
                p.x + p.width > c.col + 0.18f && p.x < c.col + 0.82f &&
                p.y + p.height > c.row + 0.18f && p.y < c.row + 0.82f
            ) {
                anyCoinHit = true
                break
            }
        }
        val updatedCoins = if (!anyCoinHit) {
            cur.coins
        } else {
            cur.coins.map { coin ->
                if (!coin.collected &&
                    p.x + p.width > coin.col + 0.18f && p.x < coin.col + 0.82f &&
                    p.y + p.height > coin.row + 0.18f && p.y < coin.row + 0.82f
                ) {
                    addScore(100)
                    addCoins(1)
                    soundEngine.playMarioCoin(sfx, vib)
                    newParticles.add(
                        MarioParticle(
                            x = coin.col + 0.5f,
                            y = coin.row + 0.3f,
                            vx = 0f,
                            vy = -2.4f,
                            colorArgb = 0xFFFFE082,
                            size = 0.20f,
                            life = 0.40f,
                            maxLife = 0.40f,
                            textPopup = "+100"
                        )
                    )
                    coin.copy(collected = true)
                } else {
                    coin
                }
            }
        }

        // 6. Kemas kini Kuasa (Cendawan & Bunga Api)
        val survivingItems = mutableListOf<MarioItem>()
        for (item in newItems) {
            if (item.collected) continue
            var itm = item
            if (itm.emergeProgress < 1f) {
                itm = itm.copy(emergeProgress = (itm.emergeProgress + dt * 2.6f).coerceAtMost(1f))
            } else if (itm.kind == ItemKind.MUSHROOM) {
                var ivx = itm.vx
                var ivy = (itm.vy + GRAVITY * dt).coerceAtMost(MAX_FALL_SPEED)
                var ix = itm.x + ivx * dt
                val checkCol = if (ivx > 0f) floor(ix + 0.8f).toInt() else floor(ix).toInt()
                if (isSolidTile(activeTiles, floor(itm.y + 0.5f).toInt(), checkCol)) {
                    ivx = -ivx
                    ix = itm.x
                }
                var iy = itm.y + ivy * dt
                val floorRow = floor(iy + 0.85f).toInt()
                if (ivy > 0f && anySolidInRow(activeTiles, floorRow, floor(ix + 0.1f).toInt(), floor(ix + 0.72f).toInt())) {
                    iy = floorRow.toFloat() - 0.85f
                    ivy = 0f
                }
                if (iy > MarioLevels.ROWS + 1f) continue
                itm = itm.copy(x = ix, y = iy, vx = ivx, vy = ivy)
            }

            val touchesPlayer = p.x + p.width > itm.x && p.x < itm.x + 0.82f &&
                p.y + p.height > itm.y && p.y < itm.y + 0.85f
            if (touchesPlayer && itm.emergeProgress >= 0.55f) {
                addScore(1000)
                soundEngine.playMarioPowerUp(sfx, vib)
                val oldH = p.height
                val nextPower = when (itm.kind) {
                    ItemKind.MUSHROOM -> if (p.power == MarioPower.SMALL) MarioPower.SUPER else p.power
                    ItemKind.FIRE_FLOWER -> MarioPower.FIRE
                }
                val newH = if (nextPower == MarioPower.SMALL) 0.92f else 1.62f
                p = p.copy(power = nextPower, y = p.y - (newH - oldH))
                newParticles.add(
                    MarioParticle(
                        x = p.x + 0.4f,
                        y = p.y - 0.3f,
                        vx = 0f,
                        vy = -2.2f,
                        colorArgb = 0xFFFFD54F,
                        size = 0.25f,
                        life = 0.9f,
                        maxLife = 0.9f,
                        textPopup = if (nextPower == MarioPower.FIRE) "FIRE MARIO!" else "SUPER!"
                    )
                )
            } else {
                survivingItems.add(itm)
            }
        }

        // 7. Kemas kini Bebola Api Mario (Musuh & Bos)
        val survivingFireballs = mutableListOf<MarioFireball>()
        val enemies = cur.enemies.toMutableList()
        var anyEnemyDied = false
        var bossState = cur.bossState
        var bossBanner: String? = null
        var bossBannerTimer = 0f
        for (fb in fireballs) {
            val nLife = fb.life - dt
            if (nLife <= 0f) continue
            val nvy = (fb.vy + GRAVITY * 0.75f * dt).coerceAtMost(13f)
            val fx = fb.x + fb.vx * dt
            var fy = fb.y + nvy * dt
            var fvy = nvy

            val wallCol = floor(fx + 0.22f).toInt()
            if (isSolidTile(activeTiles, floor(fy + 0.2f).toInt(), wallCol)) {
                spawnFireSpark(fx, fy, newParticles)
                continue
            }
            val floorRow = floor(fy + 0.42f).toInt()
            if (fvy > 0f && isSolidTile(activeTiles, floorRow, floor(fx + 0.2f).toInt())) {
                fy = floorRow.toFloat() - 0.44f
                fvy = -8.2f
            }
            if (fy > MarioLevels.ROWS + 1f) continue

            var hitEnemy = false
            for (i in enemies.indices) {
                val e = enemies[i]
                if (!e.alive || e.state == EnemyState.SQUASHED) continue
                if (fx + 0.4f > e.x && fx < e.x + 0.85f && fy + 0.4f > e.y && fy < e.y + 0.95f) {
                    enemies[i] = e.copy(alive = false)
                    anyEnemyDied = true
                    addScore(200)
                    soundEngine.playMarioStomp(sfx, vib)
                    spawnFireSpark(e.x + 0.4f, e.y + 0.4f, newParticles)
                    newParticles.add(
                        MarioParticle(e.x + 0.4f, e.y, 0f, -2.5f, 0xFFFFAB40, 0.22f, 0.55f, 0.55f, textPopup = "+200")
                    )
                    hitEnemy = true
                    break
                }
            }
            val curB = bossState
            if (!hitEnemy && curB != null && curB.activated && !curB.isDefeated &&
                fx + 0.4f > curB.x && fx < curB.x + curB.width &&
                fy + 0.4f > curB.y && fy < curB.y + curB.height
            ) {
                val fbHit = MarioBossEngine.applyFireballHit(curB, newParticles)
                bossState = fbHit.boss
                addScore(fbHit.scoreDelta)
                when {
                    fbHit.defeatedNow -> {
                        soundEngine.playMarioBossDefeat(sfx, vib)
                        bossBanner = fbHit.banner
                        bossBannerTimer = 2.4f
                    }
                    fbHit.enteredPhase2 -> {
                        soundEngine.playMarioBossRoar(sfx, vib)
                        bossBanner = fbHit.banner
                        bossBannerTimer = 1.9f
                    }
                    fbHit.hitAccepted -> {
                        soundEngine.playMarioBossHit(sfx, vib)
                    }
                }
                hitEnemy = true
            }
            if (!hitEnemy) {
                survivingFireballs.add(fb.copy(x = fx, y = fy, vy = fvy, life = nLife))
            }
        }

        // 8. Kemas kini Musuh (Goomba & Koopa Troopa) + interaksi dengan Mario
        val activeCamLeft = cur.cameraX - 4f
        val activeCamRight = cur.cameraX + 24f

        for (i in enemies.indices) {
            var e = enemies[i]
            if (!e.alive) continue

            if (e.state == EnemyState.SQUASHED) {
                val nt = e.stateTimer - dt
                if (nt <= 0f) {
                    enemies[i] = e.copy(alive = false)
                    anyEnemyDied = true
                } else {
                    enemies[i] = e.copy(stateTimer = nt)
                }
                continue
            }

            if (e.x < activeCamLeft || e.x > activeCamRight) continue

            var evx = e.vx
            var evy = (e.vy + GRAVITY * dt).coerceAtMost(MAX_FALL_SPEED)
            var ex = e.x + evx * dt
            val eH = if (e.kind == EnemyKind.KOOPA && e.state == EnemyState.WALKING) 1.12f else 0.86f
            val eW = 0.82f

            val sideCol = if (evx > 0f) floor(ex + eW).toInt() else floor(ex).toInt()
            if (isSolidTile(activeTiles, floor(e.y + eH * 0.5f).toInt(), sideCol)) {
                evx = -evx
                ex = e.x
            }

            var ey = e.y + evy * dt
            val botRow = floor(ey + eH).toInt()
            if (evy > 0f && anySolidInRow(activeTiles, botRow, floor(ex + 0.1f).toInt(), floor(ex + eW - 0.1f).toInt())) {
                ey = botRow.toFloat() - eH - 0.002f
                evy = 0f
            }

            if (ey > MarioLevels.ROWS + 1.5f) {
                enemies[i] = e.copy(alive = false)
                anyEnemyDied = true
                continue
            }

            if (e.state == EnemyState.SHELL_SLIDING) {
                for (j in enemies.indices) {
                    if (i == j) continue
                    val other = enemies[j]
                    if (!other.alive || other.state == EnemyState.SQUASHED) continue
                    if (ex + eW > other.x && ex < other.x + 0.82f && abs(ey - other.y) < 0.9f) {
                        enemies[j] = other.copy(alive = false)
                        anyEnemyDied = true
                        addScore(200)
                        soundEngine.playMarioStomp(sfx, vib)
                        spawnFireSpark(other.x + 0.4f, other.y + 0.4f, newParticles)
                    }
                }
            }

            e = e.copy(x = ex, y = ey, vx = evx, vy = evy, animPhase = e.animPhase + dt * (8f * phys.enemySpeedScale * diff.enemySpeedMult))

            val overlap = p.x + p.width > e.x + 0.06f && p.x < e.x + eW - 0.06f &&
                p.y + p.height > e.y + 0.06f && p.y < e.y + eH
            if (overlap) {
                val stomping = p.vy > 0.5f && (p.y + p.height - e.y) < (eH * 0.62f)
                if (e.state == EnemyState.SHELL_IDLE) {
                    val kickDir = if (p.x + p.width / 2f < e.x + eW / 2f) 1f else -1f
                    e = e.copy(state = EnemyState.SHELL_SLIDING, vx = kickDir * SHELL_SLIDE_SPEED, x = e.x + kickDir * 0.25f)
                    addScore(100)
                    soundEngine.playMarioStomp(sfx, vib)
                } else if (stomping) {
                    p = p.copy(vy = -9.6f)
                    soundEngine.playMarioStomp(sfx, vib)
                    if (e.kind == EnemyKind.GOOMBA) {
                        e = e.copy(state = EnemyState.SQUASHED, vx = 0f, stateTimer = 0.42f)
                        addScore(100)
                        newParticles.add(
                            MarioParticle(e.x + 0.4f, e.y, 0f, -2.5f, 0xFFFFFFFF, 0.20f, 0.50f, 0.50f, textPopup = "+100")
                        )
                    } else {
                        e = e.copy(state = EnemyState.SHELL_IDLE, vx = 0f, y = e.y + 0.24f)
                        addScore(100)
                        newParticles.add(
                            MarioParticle(e.x + 0.4f, e.y, 0f, -2.5f, 0xFF69F0AE, 0.20f, 0.50f, 0.50f, textPopup = "+100")
                        )
                    }
                } else if (p.invulnTimer <= 0f && !cur.devGodMode) {
                    if (p.power != MarioPower.SMALL) {
                        val oldH = p.height
                        val nextPower = MarioPower.SMALL
                        val newH = 0.92f
                        p = p.copy(
                            power = nextPower,
                            y = p.y + (oldH - newH),
                            invulnTimer = 2.0f,
                            vy = -5.5f
                        )
                        soundEngine.playMarioHurt(sfx, vib)
                    } else {
                        stopBgm()
                        soundEngine.playMarioHurt(sfx, vib)
                        p = p.copy(isDead = true, vy = -12.0f, vx = 0f, deadTimer = 0f)
                    }
                }
            }

            enemies[i] = e
        }

        // 8a. Kemas kini AI Bos & Peluru Bos (jika tahap mempunyai Bos)
        var bossProjectiles = cur.bossProjectiles
        val bBeforeStep = bossState
        if (bBeforeStep != null) {
            val bRes = MarioBossEngine.step(
                bossIn = bBeforeStep,
                projectilesIn = bossProjectiles,
                playerIn = p,
                tiles = activeTiles,
                difficulty = diff,
                devGodMode = cur.devGodMode,
                dt = dt,
                nextId = { nextEntityId++ },
                particles = newParticles
            )
            bossState = bRes.boss
            bossProjectiles = bRes.projectiles
            p = bRes.player
            addScore(bRes.scoreDelta)
            if (bRes.banner != null) {
                bossBanner = bRes.banner
                bossBannerTimer = bRes.bannerTimer
            }
            if (bRes.playMarioStomp) soundEngine.playMarioStomp(sfx, vib)
            if (bRes.playBossRoar) soundEngine.playMarioBossRoar(sfx, vib)
            if (bRes.playBossHit) soundEngine.playMarioBossHit(sfx, vib)
            if (bRes.playBossDefeat) soundEngine.playMarioBossDefeat(sfx, vib)
            if (bRes.playMarioHurt) {
                if (bRes.marioDied) stopBgm()
                soundEngine.playMarioHurt(sfx, vib)
            }
        }

        // 8b. Semak Pengaktifan Bendera Semakan (Checkpoint) + Chime Khas Pendek
        var activeCp = cur.activeCheckpointCol
        var cpBanner: String? = null
        var cpBannerTimer = 0f
        val cpCols = cur.levelDef.checkpointCols
        if (!p.isDead && cpCols.isNotEmpty()) {
            for (idx in cpCols.indices) {
                val cpCol = cpCols[idx]
                if ((activeCp == null || cpCol > activeCp) && p.x + p.width >= cpCol + 0.2f) {
                    activeCp = cpCol
                    addScore(500)
                    soundEngine.playMarioCheckpoint(sfx, vib)
                    cpBanner = "CHECKPOINT ${idx + 1}/${cpCols.size} AKTIF!"
                    cpBannerTimer = 1.8f
                    newParticles.add(
                        MarioParticle(
                            x = cpCol + 0.5f,
                            y = (MarioLevels.ROWS - 5).toFloat(),
                            vx = 0f,
                            vy = -2.2f,
                            colorArgb = 0xFF69F0AE,
                            size = 0.26f,
                            life = 1.2f,
                            maxLife = 1.2f,
                            textPopup = "CHECKPOINT!"
                        )
                    )
                    repeat(10) { k ->
                        newParticles.add(
                            MarioParticle(
                                x = cpCol + 0.5f,
                                y = (MarioLevels.ROWS - 4).toFloat(),
                                vx = Random.nextFloat() * 6f - 3f,
                                vy = -3.5f - Random.nextFloat() * 4f,
                                colorArgb = if (k % 2 == 0) 0xFF69F0AE else 0xFFFFD54F,
                                size = 0.16f,
                                life = 0.65f,
                                maxLife = 0.65f
                            )
                        )
                    }
                }
            }
        }

        val finalTiles = if (tilesMutated) activeTiles.toList() else cur.tiles
        val finalEnemies = if (anyEnemyDied) enemies.filter { it.alive } else enemies

        // 9. Semak Garisan Penamat (Tiang Bendera) -> Henti Tema & Buka Tahap
        if (!p.isDead && p.x + p.width >= cur.levelDef.flagCol + 0.25f) {
            stopBgm()
            val heightRatio = ((MarioLevels.ROWS - 3 - p.y) / 8f).coerceIn(0.15f, 1.0f)
            val flagBonus = (heightRatio * 2000).toInt()
            addScore(flagBonus)
            soundEngine.playMarioStageClear(sfx, vib)

            val nextLevelIdx = cur.currentLevelIndex + 1
            val updatedUnlocked = if (!cur.isDevSandbox && nextLevelIdx < MarioLevels.allLevels.size) {
                prefs.unlockMarioLevel(nextLevelIdx)
            } else {
                cur.maxUnlockedLevel
            }
            val unlockSuffix = when {
                cur.isDevSandbox -> " (MOD UJIAN)"
                nextLevelIdx < MarioLevels.allLevels.size && updatedUnlocked > cur.maxUnlockedLevel ->
                    " • WORLD ${MarioLevels.getLevel(nextLevelIdx).code} TERBUKA!"
                else -> ""
            }

            newParticles.add(
                MarioParticle(
                    x = cur.levelDef.flagCol.toFloat(),
                    y = p.y,
                    vx = 0f,
                    vy = -2.2f,
                    colorArgb = 0xFFFFD54F,
                    size = 0.28f,
                    life = 1.4f,
                    maxLife = 1.4f,
                    textPopup = "+$flagBonus!"
                )
            )
            p = p.copy(
                x = cur.levelDef.flagCol + 0.1f,
                vx = 0f,
                vy = 0f,
                reachedFlag = true,
                flagSlideTimer = 0f
            )
            _uiState.update {
                it.copy(
                    activeCheckpointCol = activeCp,
                    tiles = finalTiles,
                    player = p,
                    enemies = finalEnemies,
                    bossState = bossState,
                    bossProjectiles = emptyList(),
                    items = survivingItems,
                    fireballs = emptyList(),
                    coins = updatedCoins,
                    particles = newParticles,
                    score = score,
                    coinCount = coinCount,
                    lives = lives,
                    timeLeft = nextTimeLeft,
                    animTime = nextAnimTime,
                    maxUnlockedLevel = updatedUnlocked,
                    statusBanner = "TAHAP ${cur.levelDef.code} SELESAI! +$flagBonus$unlockSuffix",
                    bannerTimer = 2.2f
                )
            }
            return
        }

        // 10. Kamera side-scrolling licin ikut Mario (bingkai kemas dalam Arena Bos)
        val rawTargetCam = (p.x - 5.2f).coerceIn(0f, (cur.levelDef.widthCols - 16).coerceAtLeast(0).toFloat())
        val targetCamX = if (bossState != null && bossState.activated && !bossState.isDefeated) {
            val arenaCamMin = (bossState.def.arenaStartCol - 0.5f).coerceAtLeast(0f)
            val arenaCamMax = (bossState.def.arenaEndCol - 15.0f).coerceAtLeast(arenaCamMin)
            rawTargetCam.coerceIn(arenaCamMin, arenaCamMax)
        } else {
            rawTargetCam
        }
        val nextCamX = cur.cameraX + (targetCamX - cur.cameraX) * (dt * 8.5f).coerceIn(0f, 1f)

        val resolvedBanner = bossBanner ?: cpBanner ?: nextBanner
        val resolvedBannerTimer = when {
            bossBanner != null -> bossBannerTimer
            cpBanner != null -> cpBannerTimer
            else -> nextBannerTimer
        }

        _uiState.update {
            it.copy(
                activeCheckpointCol = activeCp,
                tiles = finalTiles,
                player = p,
                enemies = finalEnemies,
                bossState = bossState,
                bossProjectiles = bossProjectiles,
                items = survivingItems,
                fireballs = survivingFireballs,
                coins = updatedCoins,
                particles = newParticles,
                cameraX = nextCamX,
                score = score,
                coinCount = coinCount,
                lives = lives,
                timeLeft = nextTimeLeft,
                animTime = nextAnimTime,
                statusBanner = resolvedBanner,
                bannerTimer = resolvedBannerTimer
            )
        }
    }

    private fun spawnAmbientParticles(
        theme: MarioLevelTheme,
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        MarioWorldRegistry.findPack(theme)?.spawnAmbientParticles(theme, phys, cameraX, out)
    }

    private fun getTile(tiles: List<List<TileType>>, row: Int, col: Int): TileType {
        if (row !in tiles.indices) return TileType.EMPTY
        val r = tiles[row]
        if (col !in r.indices) return TileType.EMPTY
        return r[col]
    }

    private fun isSolidTile(tiles: List<List<TileType>>, row: Int, col: Int): Boolean {
        return getTile(tiles, row, col) != TileType.EMPTY
    }

    private fun anySolidInCol(tiles: List<List<TileType>>, col: Int, fromRow: Int, toRow: Int): Boolean {
        for (r in fromRow..toRow) {
            if (isSolidTile(tiles, r, col)) return true
        }
        return false
    }

    private fun anySolidInRow(tiles: List<List<TileType>>, row: Int, fromCol: Int, toCol: Int): Boolean {
        for (c in fromCol..toCol) {
            if (isSolidTile(tiles, row, c)) return true
        }
        return false
    }

    private fun spawnBrickShards(x: Float, y: Float, theme: MarioLevelTheme, out: MutableList<MarioParticle>) {
        val color = MarioWorldRegistry.findPack(theme)?.brickShardColor(theme) ?: 0xFFD86C34
        val dirs = listOf(-3.2f to -9.5f, 3.2f to -9.5f, -2.1f to -6.5f, 2.1f to -6.5f)
        for ((vx, vy) in dirs) {
            out.add(MarioParticle(x, y, vx, vy, color, 0.22f, 0.75f, 0.75f))
        }
    }

    private fun spawnFireSpark(x: Float, y: Float, out: MutableList<MarioParticle>) {
        repeat(8) {
            out.add(
                MarioParticle(
                    x = x,
                    y = y,
                    vx = Random.nextFloat() * 7f - 3.5f,
                    vy = Random.nextFloat() * 7f - 4.5f,
                    colorArgb = if (it % 2 == 0) 0xFFFF6D00 else 0xFFFFEB3B,
                    size = 0.16f,
                    life = 0.35f,
                    maxLife = 0.35f
                )
            )
        }
    }

    private fun updateParticles(list: List<MarioParticle>, dt: Float): List<MarioParticle> {
        if (list.isEmpty()) return emptyList()
        val out = ArrayList<MarioParticle>(list.size)
        for (pt in list) {
            val nl = pt.life - dt
            if (nl > 0f) {
                val grav = when {
                    pt.noGravity || pt.textPopup != null -> 0f
                    pt.isCoinPop -> 26f
                    else -> 28f
                }
                out.add(
                    pt.copy(
                        x = pt.x + pt.vx * dt,
                        y = pt.y + pt.vy * dt,
                        vy = pt.vy + grav * dt,
                        life = nl
                    )
                )
            }
        }
        return out
    }

    private fun saveRunToHistory(playerName: String, score: Int, worldLabel: String, clearedAll: Boolean) {
        if (historySavedForRun) return
        historySavedForRun = true
        prefs.addMatchRecord(
            MatchRecord(
                id = System.currentTimeMillis(),
                gameType = GameTypes.MARIO,
                whiteName = playerName,
                blackName = "World $worldLabel",
                resultText = if (clearedAll) "Tamat Semua ${MarioLevels.TOTAL_LEVELS} Tahap! • Skor $score" else "Game Over di World $worldLabel • Skor $score",
                totalMoves = score,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    override fun onCleared() {
        stopBgm()
        super.onCleared()
    }
}
