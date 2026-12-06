package com.muzrc.caturmy.mario

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.muzrc.caturmy.audio.ChessSoundEngine
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.GameTypes
import com.muzrc.caturmy.data.MatchRecord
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
        val s = prefs.loadSettings()
        val save = prefs.loadMarioSave()
        val bests = prefs.loadMarioBestScores(MarioLevels.TOTAL_LEVELS)
        val savedDifficulty = MarioDifficulty.fromCode(
            marioExtraPrefs.getString("mario_difficulty", MarioDifficulty.MEDIUM.code)
        )
        var maxUnlocked = prefs.loadMarioMaxUnlockedLevel()
        if (save.exists && save.levelIndex > maxUnlocked) {
            maxUnlocked = prefs.unlockMarioLevel(save.levelIndex)
        }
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
            spawnY = 10.0f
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
        val safeIdx = save.levelIndex.coerceIn(0, MarioLevels.allLevels.lastIndex)
        val syncedUnlocked = prefs.unlockMarioLevel(safeIdx)
        clearInput()
        historySavedForRun = false
        loadLevelInternal(
            levelIndex = safeIdx,
            lives = save.lives.coerceAtLeast(1),
            coins = save.coins.coerceAtLeast(0),
            score = save.score.coerceAtLeast(0),
            power = save.power,
            spawnX = save.playerX.coerceAtLeast(2.0f),
            spawnY = save.playerY.coerceIn(1.0f, 10.2f)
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
                statusBanner = "SIMPANAN DIMUAT • WORLD ${MarioLevels.getLevel(safeIdx).code}",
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
            _uiState.update {
                it.copy(
                    difficulty = difficulty,
                    enemies = adjustedEnemies,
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
        // Tidak sambung semula bunyi tema bila unpause - kekal senyap sampai ulang/dunia baru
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
        customBanner: String? = null
    ) {
        val def = MarioLevels.getLevel(levelIndex)
        val diff = _uiState.value.difficulty
        val enemySpeed = ENEMY_WALK_SPEED * def.physics.enemySpeedScale * diff.enemySpeedMult
        val enemies = def.initialEnemies.map { (c, r, kind) ->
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
                levelDef = def,
                tiles = def.tiles.map { it.toList() },
                player = MarioPlayerState(
                    x = spawnX,
                    y = safeY,
                    power = power,
                    onGround = false
                ),
                enemies = enemies,
                items = emptyList(),
                fireballs = emptyList(),
                coins = coinList,
                particles = emptyList(),
                cameraX = (spawnX - 4f).coerceAtLeast(0f),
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
    // GELUNG SIMULASI 60FPS + FIZIK KHAS 45 DUNIA + KESUKARAN + SANDBOX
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

        val mutableTiles = cur.tiles.map { it.toMutableList() }.toMutableList()
        val newParticles = updateParticles(cur.particles, dt).toMutableList()
        var score = cur.score
        var coinCount = cur.coinCount
        var lives = cur.lives
        var p = cur.player

        fun addCoins(n: Int) {
            coinCount += n
            if (coinCount >= 100) {
                coinCount -= 100
                if (!cur.isDevSandbox) lives += 1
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
                        textPopup = "1-UP!"
                    )
                )
            }
        }

        // 1. Jika Mario sedang animasi mati
        if (p.isDead) {
            val nextDeadTimer = p.deadTimer + dt
            val ny = p.y + p.vy * dt
            val nvy = p.vy + GRAVITY * dt
            p = p.copy(y = ny, vy = nvy, deadTimer = nextDeadTimer)

            if (nextDeadTimer >= 1.55f) {
                if (cur.isDevSandbox) {
                    // Mod Ujian Sandbox: respawn terus dengan kuasa ujian tanpa Game Over & tanpa ubah rekod
                    loadLevelInternal(
                        levelIndex = cur.currentLevelIndex,
                        lives = 99,
                        coins = coinCount,
                        score = score,
                        power = devSelectedPower,
                        spawnX = 2.5f,
                        spawnY = 10.0f,
                        customBanner = "MOD UJIAN • ULANG WORLD ${cur.levelDef.code}"
                    )
                    playThemeOnceForCurrentLevel()
                } else if (lives > 1) {
                    loadLevelInternal(
                        levelIndex = cur.currentLevelIndex,
                        lives = lives - 1,
                        coins = coinCount,
                        score = score,
                        power = MarioPower.SMALL,
                        spawnX = 2.5f,
                        spawnY = 10.0f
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
                    // Mod Sandbox: terus sambung ujian ke dunia seterusnya TANPA unlock / save / rekod skor!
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
                            colorArgb = if (cur.levelDef.theme == MarioLevelTheme.SNOW_ICE) 0xFFE1F5FE else 0xFFE0E0E0,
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
        if (vx > 0f) {
            val rightCol = floor(nx + p.width).toInt()
            val topRow = floor(p.y + 0.08f).toInt()
            val botRow = floor(p.y + p.height - 0.08f).toInt()
            if (anySolidInCol(mutableTiles, rightCol, topRow, botRow)) {
                nx = rightCol.toFloat() - p.width - 0.002f
                vx = 0f
            }
        } else if (vx < 0f) {
            val leftCol = floor(nx).toInt()
            val topRow = floor(p.y + 0.08f).toInt()
            val botRow = floor(p.y + p.height - 0.08f).toInt()
            if (anySolidInCol(mutableTiles, leftCol, topRow, botRow)) {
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
            if (anySolidInRow(mutableTiles, botRow, leftCol, rightCol)) {
                ny = botRow.toFloat() - p.height - 0.002f
                vy = 0f
                onGround = true
            }
        } else if (vy < 0f) {
            val topRow = floor(ny).toInt()
            val leftCol = floor(nx + 0.12f).toInt()
            val rightCol = floor(nx + p.width - 0.12f).toInt()
            if (anySolidInRow(mutableTiles, topRow, leftCol, rightCol)) {
                val hitCol = floor(nx + p.width / 2f).toInt().coerceIn(leftCol, rightCol)
                val targetCol = if (isSolidTile(mutableTiles, topRow, hitCol)) hitCol else {
                    if (isSolidTile(mutableTiles, topRow, leftCol)) leftCol else rightCol
                }
                val hitTile = getTile(mutableTiles, topRow, targetCol)
                ny = (topRow + 1).toFloat() + 0.004f
                vy = 1.2f

                when (hitTile) {
                    TileType.QUESTION_COIN -> {
                        mutableTiles[topRow][targetCol] = TileType.USED_BLOCK
                        score += 200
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
                        mutableTiles[topRow][targetCol] = TileType.USED_BLOCK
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
                            mutableTiles[topRow][targetCol] = TileType.EMPTY
                            score += 50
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

        // Jatuh ke dalam jurang / lava -> mati (termasuk dalam Mod Ujian supaya jarak lompatan boleh diuji)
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

        // 5. Kutip Syiling Terapung
        val updatedCoins = cur.coins.map { coin ->
            if (!coin.collected &&
                p.x + p.width > coin.col + 0.18f && p.x < coin.col + 0.82f &&
                p.y + p.height > coin.row + 0.18f && p.y < coin.row + 0.82f
            ) {
                score += 100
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
                if (isSolidTile(mutableTiles, floor(itm.y + 0.5f).toInt(), checkCol)) {
                    ivx = -ivx
                    ix = itm.x
                }
                var iy = itm.y + ivy * dt
                val floorRow = floor(iy + 0.85f).toInt()
                if (ivy > 0f && anySolidInRow(mutableTiles, floorRow, floor(ix + 0.1f).toInt(), floor(ix + 0.72f).toInt())) {
                    iy = floorRow.toFloat() - 0.85f
                    ivy = 0f
                }
                if (iy > MarioLevels.ROWS + 1f) continue
                itm = itm.copy(x = ix, y = iy, vx = ivx, vy = ivy)
            }

            val touchesPlayer = p.x + p.width > itm.x && p.x < itm.x + 0.82f &&
                p.y + p.height > itm.y && p.y < itm.y + 0.85f
            if (touchesPlayer && itm.emergeProgress >= 0.55f) {
                score += 1000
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

        // 7. Kemas kini Bebola Api Mario
        val survivingFireballs = mutableListOf<MarioFireball>()
        val enemies = cur.enemies.toMutableList()
        for (fb in fireballs) {
            val nLife = fb.life - dt
            if (nLife <= 0f) continue
            val nvy = (fb.vy + GRAVITY * 0.75f * dt).coerceAtMost(13f)
            val fx = fb.x + fb.vx * dt
            var fy = fb.y + nvy * dt
            var fvy = nvy

            val wallCol = floor(fx + 0.22f).toInt()
            if (isSolidTile(mutableTiles, floor(fy + 0.2f).toInt(), wallCol)) {
                spawnFireSpark(fx, fy, newParticles)
                continue
            }
            val floorRow = floor(fy + 0.42f).toInt()
            if (fvy > 0f && isSolidTile(mutableTiles, floorRow, floor(fx + 0.2f).toInt())) {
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
                    score += 200
                    soundEngine.playMarioStomp(sfx, vib)
                    spawnFireSpark(e.x + 0.4f, e.y + 0.4f, newParticles)
                    newParticles.add(
                        MarioParticle(e.x + 0.4f, e.y, 0f, -2.5f, 0xFFFFAB40, 0.22f, 0.55f, 0.55f, textPopup = "+200")
                    )
                    hitEnemy = true
                    break
                }
            }
            if (!hitEnemy) {
                survivingFireballs.add(fb.copy(x = fx, y = fy, vy = fvy, life = nLife))
            }
        }

        // 8. Kemas kini Musuh (Goomba & Koopa Troopa) + interaksi dengan Mario (Kebal Musuh jika devGodMode)
        val activeCamLeft = cur.cameraX - 4f
        val activeCamRight = cur.cameraX + 24f

        for (i in enemies.indices) {
            var e = enemies[i]
            if (!e.alive) continue

            if (e.state == EnemyState.SQUASHED) {
                val nt = e.stateTimer - dt
                enemies[i] = if (nt <= 0f) e.copy(alive = false) else e.copy(stateTimer = nt)
                continue
            }

            if (e.x < activeCamLeft || e.x > activeCamRight) continue

            var evx = e.vx
            var evy = (e.vy + GRAVITY * dt).coerceAtMost(MAX_FALL_SPEED)
            var ex = e.x + evx * dt
            val eH = if (e.kind == EnemyKind.KOOPA && e.state == EnemyState.WALKING) 1.12f else 0.86f
            val eW = 0.82f

            val sideCol = if (evx > 0f) floor(ex + eW).toInt() else floor(ex).toInt()
            if (isSolidTile(mutableTiles, floor(e.y + eH * 0.5f).toInt(), sideCol)) {
                evx = -evx
                ex = e.x
            }

            var ey = e.y + evy * dt
            val botRow = floor(ey + eH).toInt()
            if (evy > 0f && anySolidInRow(mutableTiles, botRow, floor(ex + 0.1f).toInt(), floor(ex + eW - 0.1f).toInt())) {
                ey = botRow.toFloat() - eH - 0.002f
                evy = 0f
            }

            if (ey > MarioLevels.ROWS + 1.5f) {
                enemies[i] = e.copy(alive = false)
                continue
            }

            if (e.state == EnemyState.SHELL_SLIDING) {
                for (j in enemies.indices) {
                    if (i == j) continue
                    val other = enemies[j]
                    if (!other.alive || other.state == EnemyState.SQUASHED) continue
                    if (ex + eW > other.x && ex < other.x + 0.82f && abs(ey - other.y) < 0.9f) {
                        enemies[j] = other.copy(alive = false)
                        score += 200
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
                    score += 100
                    soundEngine.playMarioStomp(sfx, vib)
                } else if (stomping) {
                    p = p.copy(vy = -9.6f)
                    soundEngine.playMarioStomp(sfx, vib)
                    if (e.kind == EnemyKind.GOOMBA) {
                        e = e.copy(state = EnemyState.SQUASHED, vx = 0f, stateTimer = 0.42f)
                        score += 100
                        newParticles.add(
                            MarioParticle(e.x + 0.4f, e.y, 0f, -2.5f, 0xFFFFFFFF, 0.20f, 0.50f, 0.50f, textPopup = "+100")
                        )
                    } else {
                        e = e.copy(state = EnemyState.SHELL_IDLE, vx = 0f, y = e.y + 0.24f)
                        score += 100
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

        // 9. Semak Garisan Penamat (Tiang Bendera) -> Henti Tema & Buka Tahap (kecuali Mod Sandbox!)
        if (!p.isDead && p.x + p.width >= cur.levelDef.flagCol + 0.25f) {
            stopBgm()
            val heightRatio = ((MarioLevels.ROWS - 3 - p.y) / 8f).coerceIn(0.15f, 1.0f)
            val flagBonus = (heightRatio * 2000).toInt()
            score += flagBonus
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
                    tiles = mutableTiles.map { row -> row.toList() },
                    player = p,
                    enemies = enemies.filter { en -> en.alive },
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

        // 10. Kamera side-scrolling licin ikut Mario
        val targetCamX = (p.x - 5.2f).coerceIn(0f, (cur.levelDef.widthCols - 16).coerceAtLeast(0).toFloat())
        val nextCamX = cur.cameraX + (targetCamX - cur.cameraX) * (dt * 8.5f).coerceIn(0f, 1f)

        _uiState.update {
            it.copy(
                tiles = mutableTiles.map { row -> row.toList() },
                player = p,
                enemies = enemies.filter { en -> en.alive },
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
                statusBanner = nextBanner,
                bannerTimer = nextBannerTimer
            )
        }
    }

    private fun spawnAmbientParticles(
        theme: MarioLevelTheme,
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        when (theme) {
            MarioLevelTheme.DESERT_PYRAMID -> {
                if (Random.nextFloat() < 0.24f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + 18f,
                            y = 2.5f + Random.nextFloat() * 8.5f,
                            vx = phys.windAccel * 2.4f,
                            vy = -0.3f,
                            colorArgb = 0xAAFFE082,
                            size = 0.13f,
                            life = 0.75f,
                            maxLife = 0.75f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.SNOW_ICE -> {
                if (Random.nextFloat() < 0.22f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 19f,
                            y = 0.2f,
                            vx = -0.9f,
                            vy = 1.6f,
                            colorArgb = 0xCCFFFFFF,
                            size = 0.12f,
                            life = 1.3f,
                            maxLife = 1.3f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.JUNGLE_NIGHT -> {
                if (Random.nextFloat() < 0.16f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 3.5f + Random.nextFloat() * 7.5f,
                            vx = Random.nextFloat() * 1.2f - 0.6f,
                            vy = -0.5f - Random.nextFloat() * 0.6f,
                            colorArgb = 0xDDCDDC39,
                            size = 0.13f,
                            life = 1.2f,
                            maxLife = 1.2f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.DEEP_OCEAN -> {
                if (Random.nextFloat() < 0.20f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 12.2f,
                            vx = Random.nextFloat() * 0.6f - 0.3f,
                            vy = -2.2f - Random.nextFloat() * 1.2f,
                            colorArgb = 0xB3B3E5FC,
                            size = 0.15f,
                            life = 1.6f,
                            maxLife = 1.6f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.SPACE_STATION -> {
                if (Random.nextFloat() < 0.18f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + 18.5f,
                            y = 1.2f + Random.nextFloat() * 10.0f,
                            vx = phys.windAccel * 2.2f,
                            vy = 0f,
                            colorArgb = 0xBB80DEEA,
                            size = 0.11f,
                            life = 0.9f,
                            maxLife = 0.9f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.DRAGON_FORTRESS -> {
                if (Random.nextFloat() < 0.22f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 12.5f,
                            vx = Random.nextFloat() * 1.4f - 0.7f,
                            vy = -2.4f - Random.nextFloat() * 1.5f,
                            colorArgb = if (Random.nextBoolean()) 0xDDFF6D00 else 0xDDFFD54F,
                            size = 0.14f,
                            life = 1.1f,
                            maxLife = 1.1f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.CYBER_CITY -> {
                // Jalur cahaya neon meluncur ke kanan ikut angin belakang
                if (Random.nextFloat() < 0.22f) {
                    out.add(
                        MarioParticle(
                            x = cameraX - 0.5f,
                            y = 1.8f + Random.nextFloat() * 9.2f,
                            vx = 10.5f + Random.nextFloat() * 3.5f,
                            vy = 0f,
                            colorArgb = if (Random.nextBoolean()) 0xCC00E5FF else 0xCCFF4081,
                            size = 0.12f,
                            life = 0.85f,
                            maxLife = 0.85f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.CLOCKWORK_FACTORY -> {
                // Kepulan wap panas naik dari kilang gear
                if (Random.nextFloat() < 0.18f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 11.8f,
                            vx = Random.nextFloat() * 0.8f - 0.4f,
                            vy = -1.8f - Random.nextFloat() * 1.0f,
                            colorArgb = 0x88CFD8DC,
                            size = 0.19f,
                            life = 1.15f,
                            maxLife = 1.15f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.ACID_SWAMP -> {
                // Gelembung toksik hijau naik dari tasik asid
                if (Random.nextFloat() < 0.20f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 12.6f,
                            vx = Random.nextFloat() * 0.6f - 0.3f,
                            vy = -1.9f - Random.nextFloat() * 1.1f,
                            colorArgb = 0xCC76FF03,
                            size = 0.15f,
                            life = 1.2f,
                            maxLife = 1.2f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.THUNDER_TOWER -> {
                // Hujan ribut turun serong mengikut angin taufan
                if (Random.nextFloat() < 0.42f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + 2f + Random.nextFloat() * 18f,
                            y = 0.2f,
                            vx = -8.2f,
                            vy = 11.5f,
                            colorArgb = 0x9990CAF9,
                            size = 0.10f,
                            life = 0.85f,
                            maxLife = 0.85f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.SAKURA_GARDEN -> {
                // Kelopak bunga sakura melayang lembut ke kanan
                if (Random.nextFloat() < 0.24f) {
                    out.add(
                        MarioParticle(
                            x = cameraX - 0.5f + Random.nextFloat() * 16f,
                            y = 0.3f,
                            vx = 2.6f + Random.nextFloat() * 1.4f,
                            vy = 1.3f + Random.nextFloat() * 0.7f,
                            colorArgb = if (Random.nextBoolean()) 0xDDFF80AB else 0xDDF8BBD0,
                            size = 0.14f,
                            life = 1.6f,
                            maxLife = 1.6f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.GALAXY_CORE -> {
                // Debu bintang emas & nebula ungu berlegar
                if (Random.nextFloat() < 0.26f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 1.0f + Random.nextFloat() * 11.0f,
                            vx = Random.nextFloat() * 2.2f - 1.1f,
                            vy = Random.nextFloat() * 1.6f - 0.8f,
                            colorArgb = if (Random.nextBoolean()) 0xDDFFD54F else 0xDDEA80FC,
                            size = 0.13f,
                            life = 1.0f,
                            maxLife = 1.0f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.BAMBOO_VALLEY -> {
                // Daun buluh zamrud melayang ditiup angin pagi
                if (Random.nextFloat() < 0.20f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 0.4f,
                            vx = -1.6f - Random.nextFloat() * 1.0f,
                            vy = 1.3f + Random.nextFloat() * 0.8f,
                            colorArgb = if (Random.nextBoolean()) 0xCC66BB6A else 0xCCA5D6A7,
                            size = 0.15f,
                            life = 1.5f,
                            maxLife = 1.5f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.GOLDEN_TEMPLE -> {
                // Habuk emas purba & percikan obor biru
                if (Random.nextFloat() < 0.18f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 2.0f + Random.nextFloat() * 9.5f,
                            vx = Random.nextFloat() * 0.8f - 0.4f,
                            vy = -1.2f - Random.nextFloat() * 0.8f,
                            colorArgb = if (Random.nextBoolean()) 0xCCFFD54F else 0xCC40C4FF,
                            size = 0.13f,
                            life = 1.2f,
                            maxLife = 1.2f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.CANDY_VILLAGE -> {
                // Taburan manik gula-gula pastel melayang
                if (Random.nextFloat() < 0.20f) {
                    val col = when (Random.nextInt(3)) {
                        0 -> 0xDDFF80AB
                        1 -> 0xDD80D8FF
                        else -> 0xDDFFE57F
                    }
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 0.3f,
                            vx = Random.nextFloat() * 1.2f - 0.6f,
                            vy = 1.4f + Random.nextFloat() * 0.8f,
                            colorArgb = col,
                            size = 0.14f,
                            life = 1.4f,
                            maxLife = 1.4f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.GHOST_SHIP -> {
                // Percikan air laut malam & zarah tanglung hijau
                if (Random.nextFloat() < 0.24f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + 18f,
                            y = 2.0f + Random.nextFloat() * 9.5f,
                            vx = -7.2f - Random.nextFloat() * 2.5f,
                            vy = -0.4f + Random.nextFloat() * 0.8f,
                            colorArgb = if (Random.nextBoolean()) 0xAA69F0AE else 0x9980DEEA,
                            size = 0.13f,
                            life = 0.9f,
                            maxLife = 0.9f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.VOLCANO_PEAK -> {
                // Hujan abu gunung berapi & bara lahar panas naik
                if (Random.nextFloat() < 0.30f) {
                    val isEmber = Random.nextBoolean()
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = if (isEmber) 12.4f else 0.4f,
                            vx = Random.nextFloat() * 1.8f - 0.9f,
                            vy = if (isEmber) (-2.8f - Random.nextFloat() * 1.6f) else (2.0f + Random.nextFloat() * 1.2f),
                            colorArgb = if (isEmber) 0xDDFF5722 else 0xAA9E9E9E,
                            size = if (isEmber) 0.14f else 0.11f,
                            life = 1.15f,
                            maxLife = 1.15f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.DIAMOND_ICE_CAVE -> {
                // Kilauan hablur berlian ais berkilau di dalam gua
                if (Random.nextFloat() < 0.22f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 1.5f + Random.nextFloat() * 9.5f,
                            vx = Random.nextFloat() * 0.6f - 0.3f,
                            vy = 0.8f + Random.nextFloat() * 0.6f,
                            colorArgb = if (Random.nextBoolean()) 0xDDE0F7FA else 0xDD84FFFF,
                            size = 0.13f,
                            life = 1.1f,
                            maxLife = 1.1f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.TIME_ZERO_ZONE -> {
                // Jalur zarah portal masa meluncur laju ke kanan
                if (Random.nextFloat() < 0.24f) {
                    out.add(
                        MarioParticle(
                            x = cameraX - 0.5f,
                            y = 1.4f + Random.nextFloat() * 9.8f,
                            vx = 11.0f + Random.nextFloat() * 3.5f,
                            vy = 0f,
                            colorArgb = if (Random.nextBoolean()) 0xCCFFD54F else 0xCC40C4FF,
                            size = 0.13f,
                            life = 0.85f,
                            maxLife = 0.85f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.GOLDEN_SKY_BRIDGE -> {
                // Serbuk cahaya kayangan emas ditiup angin tinggi
                if (Random.nextFloat() < 0.24f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + 18f,
                            y = 1.5f + Random.nextFloat() * 9.5f,
                            vx = -6.5f - Random.nextFloat() * 2.5f,
                            vy = -0.3f + Random.nextFloat() * 0.6f,
                            colorArgb = if (Random.nextBoolean()) 0xDDFFE082 else 0xCCFFFFFF,
                            size = 0.14f,
                            life = 0.95f,
                            maxLife = 0.95f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.SHADOW_THRONE -> {
                // Bara api bayang ungu-merah gerhana naik dari jurang
                if (Random.nextFloat() < 0.28f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 12.5f,
                            vx = Random.nextFloat() * 1.6f - 0.8f,
                            vy = -2.6f - Random.nextFloat() * 1.6f,
                            colorArgb = if (Random.nextBoolean()) 0xDDD500F9 else 0xDDFF1744,
                            size = 0.15f,
                            life = 1.1f,
                            maxLife = 1.1f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> {
                // Spora bercahaya neon terapung lembut di taman cendawan
                if (Random.nextFloat() < 0.22f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 2.5f + Random.nextFloat() * 9.0f,
                            vx = Random.nextFloat() * 1.2f - 0.6f,
                            vy = -0.8f - Random.nextFloat() * 0.8f,
                            colorArgb = if (Random.nextBoolean()) 0xDD18FFFF else 0xDDEA80FC,
                            size = 0.14f,
                            life = 1.3f,
                            maxLife = 1.3f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.DINO_FOSSIL_VALLEY -> {
                // Debu tanah merah prasejarah melayang ditiup bayu lembah
                if (Random.nextFloat() < 0.20f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + 18f,
                            y = 2.0f + Random.nextFloat() * 9.5f,
                            vx = -4.0f - Random.nextFloat() * 2.0f,
                            vy = 0.2f - Random.nextFloat() * 0.4f,
                            colorArgb = 0xAAFFAB91,
                            size = 0.12f,
                            life = 1.0f,
                            maxLife = 1.0f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.CLOUD_RAIL_VIADUCT -> {
                // Kepulan asap wap kereta api ekspres meluncur ke kanan
                if (Random.nextFloat() < 0.26f) {
                    out.add(
                        MarioParticle(
                            x = cameraX - 0.5f,
                            y = 1.6f + Random.nextFloat() * 8.5f,
                            vx = 9.8f + Random.nextFloat() * 3.0f,
                            vy = -0.5f - Random.nextFloat() * 0.5f,
                            colorArgb = 0x99ECEFF1,
                            size = 0.20f,
                            life = 0.95f,
                            maxLife = 0.95f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.ATLANTIS_RUINS -> {
                // Buih kristal firus naik dari runtuhan Atlantis
                if (Random.nextFloat() < 0.22f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 12.2f,
                            vx = -1.8f + Random.nextFloat() * 0.8f,
                            vy = -2.0f - Random.nextFloat() * 1.1f,
                            colorArgb = if (Random.nextBoolean()) 0xCC64FFDA else 0xB3B2EBF2,
                            size = 0.15f,
                            life = 1.5f,
                            maxLife = 1.5f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.TESLA_LAB -> {
                // Percikan bunga api statik biru-putih di makmal Tesla
                if (Random.nextFloat() < 0.26f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 1.5f + Random.nextFloat() * 9.5f,
                            vx = Random.nextFloat() * 4.4f - 2.2f,
                            vy = Random.nextFloat() * 3.2f - 1.6f,
                            colorArgb = if (Random.nextBoolean()) 0xEE00E5FF else 0xEEFFFFFF,
                            size = 0.12f,
                            life = 0.55f,
                            maxLife = 0.55f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.ORIGAMI_WORLD -> {
                // Serpihan kertas origami pastel melayang ditiup angin depan
                if (Random.nextFloat() < 0.22f) {
                    val col = when (Random.nextInt(3)) {
                        0 -> 0xDDFFF59D
                        1 -> 0xDDFFAB91
                        else -> 0xDD80DEEA
                    }
                    out.add(
                        MarioParticle(
                            x = cameraX + 18f,
                            y = 0.6f + Random.nextFloat() * 9.5f,
                            vx = -6.8f - Random.nextFloat() * 2.4f,
                            vy = 1.1f + Random.nextFloat() * 0.9f,
                            colorArgb = col,
                            size = 0.16f,
                            life = 1.15f,
                            maxLife = 1.15f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.FLOATING_LIBRARY -> {
                // Debu cahaya sihir emas & helaian buku bercahaya terapung
                if (Random.nextFloat() < 0.22f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 1.5f + Random.nextFloat() * 9.5f,
                            vx = Random.nextFloat() * 1.4f - 0.7f,
                            vy = -1.0f - Random.nextFloat() * 0.7f,
                            colorArgb = if (Random.nextBoolean()) 0xDDFFD54F else 0xDDFFF9C4,
                            size = 0.14f,
                            life = 1.3f,
                            maxLife = 1.3f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.AIRSHIP_ARMADA -> {
                // Asap enjin & bara ribut ditiup angin kencang armada
                if (Random.nextFloat() < 0.28f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + 18.5f,
                            y = 1.8f + Random.nextFloat() * 9.5f,
                            vx = -9.5f - Random.nextFloat() * 3.0f,
                            vy = -0.6f + Random.nextFloat() * 1.2f,
                            colorArgb = if (Random.nextBoolean()) 0xAAFFAB40 else 0x88B0BEC5,
                            size = 0.15f,
                            life = 0.85f,
                            maxLife = 0.85f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.OMEGA_CITADEL -> {
                // Percikan plasma dimensi emas-merah-biru di Kubu Omega
                if (Random.nextFloat() < 0.30f) {
                    val col = when (Random.nextInt(3)) {
                        0 -> 0xEEFFD54F
                        1 -> 0xEEFF1744
                        else -> 0xEE00E5FF
                    }
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 12.4f,
                            vx = Random.nextFloat() * 2.0f - 1.0f,
                            vy = -2.8f - Random.nextFloat() * 1.8f,
                            colorArgb = col,
                            size = 0.15f,
                            life = 1.05f,
                            maxLife = 1.05f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.SHINOBI_ROOFTOPS -> {
                // Daun malam gelap & percikan tanglung merah shinobi melayang
                if (Random.nextFloat() < 0.22f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 0.4f,
                            vx = -2.2f - Random.nextFloat() * 1.2f,
                            vy = 1.4f + Random.nextFloat() * 0.9f,
                            colorArgb = if (Random.nextBoolean()) 0xCCEF5350 else 0xBB90A4AE,
                            size = 0.15f,
                            life = 1.4f,
                            maxLife = 1.4f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.MINE_RAIL_TUNNEL -> {
                // Percikan debu bijih emas & kilauan lampu lombong
                if (Random.nextFloat() < 0.20f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + Random.nextFloat() * 18f,
                            y = 1.8f + Random.nextFloat() * 9.5f,
                            vx = Random.nextFloat() * 1.0f - 0.5f,
                            vy = -0.7f - Random.nextFloat() * 0.6f,
                            colorArgb = if (Random.nextBoolean()) 0xDDFFD54F else 0xAAFFAB40,
                            size = 0.13f,
                            life = 1.15f,
                            maxLife = 1.15f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.MIDNIGHT_CIRCUS -> {
                // Konfeti sarkas warna-warni melayang ceria ke kanan
                if (Random.nextFloat() < 0.25f) {
                    val col = when (Random.nextInt(3)) {
                        0 -> 0xEEFF5252
                        1 -> 0xEEFFD740
                        else -> 0xEE40C4FF
                    }
                    out.add(
                        MarioParticle(
                            x = cameraX - 0.4f + Random.nextFloat() * 16f,
                            y = 0.4f,
                            vx = 3.2f + Random.nextFloat() * 1.6f,
                            vy = 1.6f + Random.nextFloat() * 1.0f,
                            colorArgb = col,
                            size = 0.15f,
                            life = 1.45f,
                            maxLife = 1.45f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.MAGNETIC_CITY -> {
                // Jalur zarah medan magnet merah-biru meluncur ke kiri
                if (Random.nextFloat() < 0.26f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + 18.2f,
                            y = 1.5f + Random.nextFloat() * 9.5f,
                            vx = -10.2f - Random.nextFloat() * 3.0f,
                            vy = 0f,
                            colorArgb = if (Random.nextBoolean()) 0xDDFF5252 else 0xDD448AFF,
                            size = 0.13f,
                            life = 0.85f,
                            maxLife = 0.85f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.POLAR_AURORA_PEAKS -> {
                // Hablur salji kutub & serbuk aurora hijau-ungu melayang
                if (Random.nextFloat() < 0.26f) {
                    val col = when (Random.nextInt(3)) {
                        0 -> 0xDD69F0AE
                        1 -> 0xDDEA80FC
                        else -> 0xDDFFFFFF
                    }
                    out.add(
                        MarioParticle(
                            x = cameraX + 18f,
                            y = 0.4f + Random.nextFloat() * 9.5f,
                            vx = -5.8f - Random.nextFloat() * 2.2f,
                            vy = 1.2f + Random.nextFloat() * 0.9f,
                            colorArgb = col,
                            size = 0.13f,
                            life = 1.2f,
                            maxLife = 1.2f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.TOY_BLOCK_TOWN -> {
                // Zarah blok mainan warna primer ceria ditiup angin dorong
                if (Random.nextFloat() < 0.22f) {
                    val col = when (Random.nextInt(3)) {
                        0 -> 0xEEFF5252
                        1 -> 0xEEFFEB3B
                        else -> 0xEE29B6F6
                    }
                    out.add(
                        MarioParticle(
                            x = cameraX - 0.5f,
                            y = 1.4f + Random.nextFloat() * 9.2f,
                            vx = 8.4f + Random.nextFloat() * 2.8f,
                            vy = 0.3f - Random.nextFloat() * 0.6f,
                            colorArgb = col,
                            size = 0.15f,
                            life = 1.0f,
                            maxLife = 1.0f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.HOURGLASS_SANDSTORM -> {
                // Ribut butiran pasir emas deras melintang laju ke kiri
                if (Random.nextFloat() < 0.38f) {
                    out.add(
                        MarioParticle(
                            x = cameraX + 18.5f,
                            y = 1.2f + Random.nextFloat() * 10.2f,
                            vx = -13.5f - Random.nextFloat() * 3.5f,
                            vy = 0.5f - Random.nextFloat() * 1.0f,
                            colorArgb = if (Random.nextBoolean()) 0xCCFFD54F else 0xBBFFB74D,
                            size = 0.13f,
                            life = 0.72f,
                            maxLife = 0.72f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.SOLAR_CORE_REACTOR -> {
                // Percikan suar suria menyala meluncur pantas ke kanan
                if (Random.nextFloat() < 0.30f) {
                    out.add(
                        MarioParticle(
                            x = cameraX - 0.5f,
                            y = 1.4f + Random.nextFloat() * 10.0f,
                            vx = 11.2f + Random.nextFloat() * 3.2f,
                            vy = -0.8f + Random.nextFloat() * 1.6f,
                            colorArgb = if (Random.nextBoolean()) 0xEEFFF176 else 0xEEFF6D00,
                            size = 0.15f,
                            life = 0.85f,
                            maxLife = 0.85f,
                            noGravity = true
                        )
                    )
                }
            }
            MarioLevelTheme.COSMIC_EMPEROR_PALACE -> {
                // Debu bintang emas-putih & percikan lohong hitam ditarik ke kiri
                if (Random.nextFloat() < 0.32f) {
                    val col = when (Random.nextInt(3)) {
                        0 -> 0xEEFFFFFF
                        1 -> 0xEEFFD54F
                        else -> 0xEEB388FF
                    }
                    out.add(
                        MarioParticle(
                            x = cameraX + 18.2f,
                            y = 1.2f + Random.nextFloat() * 10.5f,
                            vx = -8.6f - Random.nextFloat() * 2.8f,
                            vy = -1.2f + Random.nextFloat() * 2.4f,
                            colorArgb = col,
                            size = 0.14f,
                            life = 1.0f,
                            maxLife = 1.0f,
                            noGravity = true
                        )
                    )
                }
            }
            else -> Unit
        }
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
        val color = when (theme) {
            MarioLevelTheme.OVERWORLD -> 0xFFD86C34
            MarioLevelTheme.UNDERGROUND -> 0xFF5C85D6
            MarioLevelTheme.LAVA_CASTLE -> 0xFF78909C
            MarioLevelTheme.SKY_CLOUD -> 0xFFE3F2FD
            MarioLevelTheme.DESERT_PYRAMID -> 0xFFE6B566
            MarioLevelTheme.SNOW_ICE -> 0xFF81D4FA
            MarioLevelTheme.CRYSTAL_CAVERN -> 0xFFAB47BC
            MarioLevelTheme.FINAL_FORTRESS -> 0xFF455A64
            MarioLevelTheme.JUNGLE_NIGHT -> 0xFF43A047
            MarioLevelTheme.DEEP_OCEAN -> 0xFF26C6DA
            MarioLevelTheme.SPACE_STATION -> 0xFF90A4AE
            MarioLevelTheme.DRAGON_FORTRESS -> 0xFF8D1C1C
            MarioLevelTheme.CYBER_CITY -> 0xFF00E5FF
            MarioLevelTheme.CLOCKWORK_FACTORY -> 0xFFB87333
            MarioLevelTheme.ACID_SWAMP -> 0xFF558B2F
            MarioLevelTheme.THUNDER_TOWER -> 0xFF546E7A
            MarioLevelTheme.SAKURA_GARDEN -> 0xFFF48FB1
            MarioLevelTheme.GALAXY_CORE -> 0xFFAB47BC
            MarioLevelTheme.BAMBOO_VALLEY -> 0xFF66BB6A
            MarioLevelTheme.GOLDEN_TEMPLE -> 0xFFFFCA28
            MarioLevelTheme.CANDY_VILLAGE -> 0xFFFF80AB
            MarioLevelTheme.GHOST_SHIP -> 0xFF5D4037
            MarioLevelTheme.VOLCANO_PEAK -> 0xFFD84315
            MarioLevelTheme.DIAMOND_ICE_CAVE -> 0xFF84FFFF
            MarioLevelTheme.TIME_ZERO_ZONE -> 0xFF40C4FF
            MarioLevelTheme.GOLDEN_SKY_BRIDGE -> 0xFFFFD54F
            MarioLevelTheme.SHADOW_THRONE -> 0xFF7B1FA2
            MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> 0xFF18FFFF
            MarioLevelTheme.DINO_FOSSIL_VALLEY -> 0xFFD84315
            MarioLevelTheme.CLOUD_RAIL_VIADUCT -> 0xFF90A4AE
            MarioLevelTheme.ATLANTIS_RUINS -> 0xFF26A69A
            MarioLevelTheme.TESLA_LAB -> 0xFF00E5FF
            MarioLevelTheme.ORIGAMI_WORLD -> 0xFFFF8A65
            MarioLevelTheme.FLOATING_LIBRARY -> 0xFFFFCA28
            MarioLevelTheme.AIRSHIP_ARMADA -> 0xFF8D6E63
            MarioLevelTheme.OMEGA_CITADEL -> 0xFFFF1744
            MarioLevelTheme.SHINOBI_ROOFTOPS -> 0xFFEF5350
            MarioLevelTheme.MINE_RAIL_TUNNEL -> 0xFFFFCA28
            MarioLevelTheme.MIDNIGHT_CIRCUS -> 0xFFFF5252
            MarioLevelTheme.MAGNETIC_CITY -> 0xFF448AFF
            MarioLevelTheme.POLAR_AURORA_PEAKS -> 0xFF69F0AE
            MarioLevelTheme.TOY_BLOCK_TOWN -> 0xFFFFEB3B
            MarioLevelTheme.HOURGLASS_SANDSTORM -> 0xFFFFB74D
            MarioLevelTheme.SOLAR_CORE_REACTOR -> 0xFFFF6D00
            MarioLevelTheme.COSMIC_EMPEROR_PALACE -> 0xFFFFD54F
        }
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
