package com.muzrc.caturmy.fighting

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import com.muzrc.caturmy.audio.ChessSoundEngine
import com.muzrc.caturmy.bot.BotDifficulty
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.GameTypes
import com.muzrc.caturmy.data.MatchRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class StickmanViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        // Ruang koordinat maya berkadaran (skala automatik ke semua saiz telefon & tab)
        const val WORLD_W = 1000f
        const val WORLD_H = 560f
        const val FLOOR_Y = 475f // Kedudukan lantai dalam koordinat maya
        const val FIGHTER_HEIGHT = 228f // ~41% tinggi arena supaya watak besar & gagah di tab!
        private const val GRAVITY = 2150f
        private const val JUMP_VEL = 790f
        private const val MOVE_SPEED = 330f
        private const val ORB_SPEED = 740f
    }

    private val prefs = AppPreferences(application)
    private val soundEngine = ChessSoundEngine(application)

    private var p1Input = FighterInput()
    private var p2Input = FighterInput()
    private var botThinkTimer = 0f
    private var botCurrentInput = FighterInput()
    private var nextOrbId = 1L
    private var roundTransitionTimer = 0f
    private var recordSavedForMatch = false

    private val _uiState = MutableStateFlow(StickmanUiState())
    val uiState: StateFlow<StickmanUiState> = _uiState.asStateFlow()

    init {
        val s = prefs.loadSettings()
        _uiState.value = StickmanUiState(
            p1Name = s.stickmanP1Name,
            p2Name = s.stickmanP2Name,
            vsBot = s.stickmanVsBot,
            botDifficulty = BotDifficulty.fromCode(s.stickmanBotLevel),
            arenaTheme = ArenaTheme.fromCode(s.stickmanArena)
        )
        startNewMatch()
    }

    fun setP1Input(update: (FighterInput) -> FighterInput) {
        p1Input = update(p1Input)
    }

    fun setP2Input(update: (FighterInput) -> FighterInput) {
        p2Input = update(p2Input)
    }

    fun clearAllInputs() {
        p1Input = FighterInput()
        p2Input = FighterInput()
    }

    fun saveNames(p1: String, p2: String) {
        prefs.saveStickmanNames(p1, p2)
        val s = prefs.loadSettings()
        _uiState.update { it.copy(p1Name = s.stickmanP1Name, p2Name = s.stickmanP2Name) }
    }

    fun updateOptions(vsBot: Boolean, difficulty: BotDifficulty, arena: ArenaTheme) {
        val modeChanged = vsBot != _uiState.value.vsBot
        prefs.saveStickmanOptions(vsBot, difficulty.code, arena.code)
        _uiState.update {
            it.copy(
                vsBot = vsBot,
                botDifficulty = difficulty,
                arenaTheme = arena
            )
        }
        if (modeChanged) {
            startNewMatch()
        }
    }

    fun startNewMatch() {
        clearAllInputs()
        botCurrentInput = FighterInput()
        botThinkTimer = 0f
        roundTransitionTimer = 0f
        recordSavedForMatch = false

        _uiState.update { state ->
            state.copy(
                p1 = createFreshFighter(1, 240f, 1, Color(0xFF00E5FF)),
                p2 = createFreshFighter(2, 760f, -1, Color(0xFFFF3D57)),
                orbs = emptyList(),
                sparks = emptyList(),
                roundNumber = 1,
                p1RoundsWon = 0,
                p2RoundsWon = 0,
                totalHitsLanded = 0,
                screenShake = 0f,
                bannerText = "PUSINGAN 1 • LAWAN!",
                bannerTimer = 1.3f,
                isRoundOver = false,
                isMatchOver = false,
                matchWinnerId = null
            )
        }
    }

    private fun startNextRound(roundNum: Int) {
        clearAllInputs()
        botCurrentInput = FighterInput()
        roundTransitionTimer = 0f
        _uiState.update { state ->
            state.copy(
                p1 = createFreshFighter(1, 240f, 1, Color(0xFF00E5FF)),
                p2 = createFreshFighter(2, 760f, -1, Color(0xFFFF3D57)),
                orbs = emptyList(),
                sparks = emptyList(),
                roundNumber = roundNum,
                screenShake = 0f,
                bannerText = "PUSINGAN $roundNum • LAWAN!",
                bannerTimer = 1.3f,
                isRoundOver = false
            )
        }
    }

    private fun createFreshFighter(id: Int, startX: Float, facing: Int, color: Color): FighterState {
        return FighterState(
            id = id,
            x = startX,
            y = 0f,
            vx = 0f,
            vy = 0f,
            facing = facing,
            hp = 100,
            energy = 25f,
            action = FighterAction.IDLE,
            color = color
        )
    }

    fun stepFrame(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0.001f, 0.045f)
        val cur = _uiState.value
        val settings = prefs.loadSettings()

        // Kemas kini zarah percikan & gegaran skrin walaupun pusingan tamat
        val updatedSparks = updateSparks(cur.sparks, dt)
        val nextShake = (cur.screenShake - dt * 28f).coerceAtLeast(0f)
        val nextBannerTimer = (cur.bannerTimer - dt).coerceAtLeast(0f)
        val nextBannerText = if (nextBannerTimer <= 0f && !cur.isRoundOver && !cur.isMatchOver) null else cur.bannerText

        if (cur.isMatchOver) {
            _uiState.update { it.copy(sparks = updatedSparks, screenShake = nextShake) }
            return
        }

        if (cur.isRoundOver) {
            roundTransitionTimer -= dt
            _uiState.update { it.copy(sparks = updatedSparks, screenShake = nextShake) }
            if (roundTransitionTimer <= 0f) {
                startNextRound(cur.roundNumber + 1)
            }
            return
        }

        // Kawalan Bot jika mod 1P vs Bot aktif
        val activeP2Input = if (cur.vsBot) {
            computeBotInput(cur.p2, cur.p1, cur.orbs, cur.botDifficulty, dt)
        } else {
            p2Input
        }

        val spawnedOrbs = mutableListOf<EnergyOrb>()
        val spawnedSparks = mutableListOf<HitSpark>()
        var shakeImpulse = 0f
        var hitsAdded = 0

        // Kemas kini fizik & aksi kedua-dua pejuang
        var f1 = stepFighter(cur.p1, cur.p2, p1Input, dt, settings.soundEnabled, settings.vibrationEnabled, spawnedOrbs, spawnedSparks)
        var f2 = stepFighter(cur.p2, cur.p1, activeP2Input, dt, settings.soundEnabled, settings.vibrationEnabled, spawnedOrbs, spawnedSparks)

        // Halang watak bertindih terlalu rapat
        val minDist = 72f
        val dx = f2.x - f1.x
        if (abs(dx) < minDist && abs(f1.y - f2.y) < 120f) {
            val push = (minDist - abs(dx)) / 2f
            if (dx >= 0f) {
                f1 = f1.copy(x = (f1.x - push).coerceIn(75f, WORLD_W - 75f))
                f2 = f2.copy(x = (f2.x + push).coerceIn(75f, WORLD_W - 75f))
            } else {
                f1 = f1.copy(x = (f1.x + push).coerceIn(75f, WORLD_W - 75f))
                f2 = f2.copy(x = (f2.x - push).coerceIn(75f, WORLD_W - 75f))
            }
        }

        // Semak pukulan jarak dekat P1 -> P2
        val hit1 = checkMeleeHit(f1, f2, settings.soundEnabled, settings.vibrationEnabled, spawnedSparks)
        f1 = hit1.first
        f2 = hit1.second
        if (hit1.third > 0f) {
            shakeImpulse = maxOf(shakeImpulse, hit1.third)
            hitsAdded++
        }

        // Semak pukulan jarak dekat P2 -> P1
        val hit2 = checkMeleeHit(f2, f1, settings.soundEnabled, settings.vibrationEnabled, spawnedSparks)
        f2 = hit2.first
        f1 = hit2.second
        if (hit2.third > 0f) {
            shakeImpulse = maxOf(shakeImpulse, hit2.third)
            hitsAdded++
        }

        // Kemas kini bebola tenaga Kuasa Khas & kesan hentaman
        val survivingOrbs = mutableListOf<EnergyOrb>()
        for (orb in (cur.orbs + spawnedOrbs)) {
            val nx = orb.x + orb.vx * dt
            val nLife = orb.life - dt
            if (nx < -40f || nx > WORLD_W + 40f || nLife <= 0f) continue

            // Ekor cahaya zarah halus
            if (Random.nextFloat() < 0.55f) {
                spawnedSparks.add(
                    HitSpark(
                        x = nx,
                        y = orb.y + Random.nextFloat() * 18f - 9f,
                        vx = -orb.vx * 0.12f,
                        vy = Random.nextFloat() * 50f - 25f,
                        color = orb.color,
                        radius = Random.nextFloat() * 6f + 4f,
                        life = 0.22f,
                        maxLife = 0.22f
                    )
                )
            }

            val target = if (orb.ownerId == 1) f2 else f1
            val targetCenterY = FLOOR_Y - target.y - FIGHTER_HEIGHT * 0.52f
            val hitOrb = abs(nx - target.x) < 58f && abs(orb.y - targetCenterY) < FIGHTER_HEIGHT * 0.48f

            if (hitOrb) {
                val blocked = target.action == FighterAction.BLOCK
                val dmg = if (blocked) 8 else 24
                val knockDir = if (orb.vx >= 0f) 1f else -1f
                val updatedTarget = target.copy(
                    hp = (target.hp - dmg).coerceAtLeast(0),
                    energy = (target.energy + 12f).coerceAtMost(100f),
                    vx = knockDir * (if (blocked) 240f else 560f),
                    vy = if (blocked) target.vy else 320f,
                    action = if (blocked) FighterAction.BLOCK else FighterAction.HURT,
                    actionTimer = if (blocked) 0.18f else 0.34f,
                    actionDuration = if (blocked) 0.18f else 0.34f,
                    hurtFlash = 0.25f
                )
                if (orb.ownerId == 1) f2 = updatedTarget else f1 = updatedTarget
                hitsAdded++
                shakeImpulse = maxOf(shakeImpulse, if (blocked) 7f else 18f)
                soundEngine.playSpecialBoom(settings.soundEnabled, settings.vibrationEnabled)
                spawnExplosionSparks(nx, orb.y, orb.color, spawnedSparks)
            } else {
                survivingOrbs.add(orb.copy(x = nx, life = nLife))
            }
        }

        // Semak K.O.
        if (f1.hp <= 0 || f2.hp <= 0) {
            soundEngine.playFightKO(settings.soundEnabled, settings.vibrationEnabled)
            val p1WonRound = f2.hp <= 0 && f1.hp > 0
            val p2WonRound = f1.hp <= 0 && f2.hp > 0
            val newP1Wins = cur.p1RoundsWon + if (p1WonRound) 1 else 0
            val newP2Wins = cur.p2RoundsWon + if (p2WonRound) 1 else 0

            if (f1.hp <= 0) f1 = f1.copy(action = FighterAction.KO, vx = -f1.facing * 260f)
            if (f2.hp <= 0) f2 = f2.copy(action = FighterAction.KO, vx = -f2.facing * 260f)

            val matchOver = newP1Wins >= 2 || newP2Wins >= 2
            val p2Label = if (cur.vsBot) "Bot (${cur.botDifficulty.labelBm})" else cur.p2Name
            val banner = when {
                matchOver && newP1Wins >= 2 -> "K.O.! ${cur.p1Name} JUARA!"
                matchOver && newP2Wins >= 2 -> "K.O.! $p2Label JUARA!"
                p1WonRound -> "K.O.! ${cur.p1Name} Menang Pusingan ${cur.roundNumber}"
                p2WonRound -> "K.O.! $p2Label Menang Pusingan ${cur.roundNumber}"
                else -> "DOUBLE K.O.!"
            }

            if (matchOver) {
                saveMatchHistory(
                    p1Name = cur.p1Name,
                    p2Label = p2Label,
                    p1Wins = newP1Wins,
                    p2Wins = newP2Wins,
                    totalHits = cur.totalHitsLanded + hitsAdded,
                    arenaLabel = cur.arenaTheme.label
                )
            } else {
                roundTransitionTimer = 1.9f
            }

            _uiState.update {
                it.copy(
                    p1 = f1,
                    p2 = f2,
                    orbs = emptyList(),
                    sparks = updatedSparks + spawnedSparks,
                    p1RoundsWon = newP1Wins,
                    p2RoundsWon = newP2Wins,
                    totalHitsLanded = it.totalHitsLanded + hitsAdded,
                    screenShake = 20f,
                    bannerText = banner,
                    bannerTimer = 2.0f,
                    isRoundOver = !matchOver,
                    isMatchOver = matchOver,
                    matchWinnerId = if (matchOver) (if (newP1Wins >= 2) 1 else 2) else null
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                p1 = f1,
                p2 = f2,
                orbs = survivingOrbs,
                sparks = updatedSparks + spawnedSparks,
                totalHitsLanded = it.totalHitsLanded + hitsAdded,
                screenShake = maxOf(nextShake, shakeImpulse),
                bannerText = nextBannerText,
                bannerTimer = nextBannerTimer
            )
        }
    }

    private fun stepFighter(
        f: FighterState,
        opponent: FighterState,
        input: FighterInput,
        dt: Float,
        soundOn: Boolean,
        vibOn: Boolean,
        outOrbs: MutableList<EnergyOrb>,
        outSparks: MutableList<HitSpark>
    ): FighterState {
        var x = f.x
        var y = f.y
        var vx = f.vx
        var vy = f.vy
        var facing = f.facing
        var energy = (f.energy + dt * 5.2f).coerceAtMost(100f) // Cas tenaga pasif perlahan
        var action = f.action
        var actionTimer = (f.actionTimer - dt).coerceAtLeast(0f)
        var actionDuration = f.actionDuration
        var hasHit = f.hasHitThisAction
        var walkPhase = f.walkPhase
        val hurtFlash = (f.hurtFlash - dt).coerceAtLeast(0f)

        val lockedInAction = action in listOf(FighterAction.PUNCH, FighterAction.KICK, FighterAction.SPECIAL, FighterAction.HURT) && actionTimer > 0f

        if (!lockedInAction) {
            hasHit = false
            // Menghadap lawan secara automatik bila tidak sedang menyerang
            facing = if (opponent.x >= x) 1 else -1

            when {
                input.special && energy >= 100f -> {
                    action = FighterAction.SPECIAL
                    actionDuration = 0.36f
                    actionTimer = actionDuration
                    energy = 0f
                    vx = 0f
                    val orbX = x + facing * 64f
                    val orbY = FLOOR_Y - y - FIGHTER_HEIGHT * 0.56f
                    outOrbs.add(
                        EnergyOrb(
                            id = nextOrbId++,
                            ownerId = f.id,
                            x = orbX,
                            y = orbY,
                            vx = facing * ORB_SPEED,
                            color = f.color
                        )
                    )
                    spawnBurstSparks(orbX, orbY, f.color, 10, outSparks)
                    soundEngine.playSpecialFire(soundOn, vibOn)
                }
                input.kick -> {
                    action = FighterAction.KICK
                    actionDuration = 0.34f
                    actionTimer = actionDuration
                    vx = facing * 130f
                    soundEngine.playFightWhoosh(soundOn)
                }
                input.punch -> {
                    action = FighterAction.PUNCH
                    actionDuration = 0.24f
                    actionTimer = actionDuration
                    vx = facing * 90f
                    soundEngine.playFightWhoosh(soundOn)
                }
                input.block -> {
                    action = FighterAction.BLOCK
                    vx *= 0.72f
                }
                else -> {
                    val moveDir = (if (input.right) 1f else 0f) - (if (input.left) 1f else 0f)
                    vx = moveDir * MOVE_SPEED
                    if (moveDir != 0f) {
                        walkPhase += dt * 13f
                        action = if (y > 2f) FighterAction.JUMP else FighterAction.WALK
                    } else {
                        action = if (y > 2f) FighterAction.JUMP else FighterAction.IDLE
                    }
                }
            }

            if (input.jump && y <= 1f && action != FighterAction.BLOCK && action != FighterAction.SPECIAL) {
                vy = JUMP_VEL
                action = FighterAction.JUMP
            }
        } else {
            // Geseran perlahan semasa aksi serangan / hurt
            vx *= (1f - dt * 6.5f).coerceIn(0f, 1f)
            if (actionTimer <= 0f) {
                action = if (y > 2f) FighterAction.JUMP else FighterAction.IDLE
            }
        }

        // Fizik kedudukan & graviti
        x = (x + vx * dt).coerceIn(75f, WORLD_W - 75f)
        vy -= GRAVITY * dt
        y += vy * dt
        if (y <= 0f) {
            y = 0f
            vy = 0f
            if (action == FighterAction.JUMP) {
                action = FighterAction.IDLE
            }
        }

        return f.copy(
            x = x,
            y = y,
            vx = vx,
            vy = vy,
            facing = facing,
            energy = energy,
            action = action,
            actionTimer = actionTimer,
            actionDuration = actionDuration,
            hasHitThisAction = hasHit,
            walkPhase = walkPhase,
            hurtFlash = hurtFlash
        )
    }

    private fun checkMeleeHit(
        attacker: FighterState,
        defender: FighterState,
        soundOn: Boolean,
        vibOn: Boolean,
        outSparks: MutableList<HitSpark>
    ): Triple<FighterState, FighterState, Float> {
        if (attacker.hasHitThisAction) return Triple(attacker, defender, 0f)
        if (attacker.action != FighterAction.PUNCH && attacker.action != FighterAction.KICK) {
            return Triple(attacker, defender, 0f)
        }

        // Tetingkap aktif hentaman (tengah-tengah animasi pukulan)
        val progress = if (attacker.actionDuration > 0f) {
            1f - (attacker.actionTimer / attacker.actionDuration)
        } else 0f
        if (progress !in 0.25f..0.72f) return Triple(attacker, defender, 0f)

        val isKick = attacker.action == FighterAction.KICK
        val range = if (isKick) 142f else 116f
        val dx = defender.x - attacker.x
        val inFront = (attacker.facing == 1 && dx in -10f..range) || (attacker.facing == -1 && dx in -range..10f)
        val verticalOverlap = abs(attacker.y - defender.y) < 115f

        if (!inFront || !verticalOverlap) return Triple(attacker, defender, 0f)

        val blocked = defender.action == FighterAction.BLOCK
        val damage = when {
            blocked && isKick -> 4
            blocked -> 2
            isKick -> 14
            else -> 9
        }

        val hitX = (attacker.x + defender.x) / 2f + attacker.facing * 18f
        val hitY = FLOOR_Y - defender.y - FIGHTER_HEIGHT * (if (isKick) 0.44f else 0.64f)

        val updatedAttacker = attacker.copy(
            hasHitThisAction = true,
            energy = (attacker.energy + if (isKick) 18f else 13f).coerceAtMost(100f)
        )

        val updatedDefender = defender.copy(
            hp = (defender.hp - damage).coerceAtLeast(0),
            energy = (defender.energy + if (blocked) 14f else 9f).coerceAtMost(100f),
            vx = attacker.facing * (if (blocked) 170f else if (isKick) 430f else 260f),
            vy = if (!blocked && isKick) 220f else defender.vy,
            action = if (blocked) FighterAction.BLOCK else FighterAction.HURT,
            actionTimer = if (blocked) 0.16f else if (isKick) 0.28f else 0.20f,
            actionDuration = if (blocked) 0.16f else if (isKick) 0.28f else 0.20f,
            hurtFlash = if (blocked) 0.10f else 0.20f
        )

        if (blocked) {
            soundEngine.playFightBlock(soundOn, vibOn)
            spawnBurstSparks(hitX, hitY, Color(0xFFFFFFFF), 7, outSparks)
        } else {
            soundEngine.playFightHit(heavy = isKick, soundEnabled = soundOn, vibrationEnabled = vibOn)
            spawnBurstSparks(hitX, hitY, Color(0xFFFFD54F), if (isKick) 14 else 9, outSparks)
        }

        val shake = when {
            blocked -> 3f
            isKick -> 11f
            else -> 6f
        }
        return Triple(updatedAttacker, updatedDefender, shake)
    }

    private fun computeBotInput(
        bot: FighterState,
        player: FighterState,
        orbs: List<EnergyOrb>,
        difficulty: BotDifficulty,
        dt: Float
    ): FighterInput {
        botThinkTimer -= dt
        if (botThinkTimer > 0f) return botCurrentInput

        botThinkTimer = when (difficulty) {
            BotDifficulty.EASY -> Random.nextFloat() * 0.28f + 0.26f
            BotDifficulty.MEDIUM -> Random.nextFloat() * 0.16f + 0.14f
            BotDifficulty.HARD -> Random.nextFloat() * 0.09f + 0.06f
        }

        val dx = player.x - bot.x
        val dist = abs(dx)
        val incomingOrb = orbs.firstOrNull { it.ownerId == 1 && abs(it.x - bot.x) < 260f }

        // Elak atau tepis bebola kuasa khas lawan
        if (incomingOrb != null) {
            val reactChance = when (difficulty) {
                BotDifficulty.EASY -> 0.35f
                BotDifficulty.MEDIUM -> 0.68f
                BotDifficulty.HARD -> 0.90f
            }
            if (Random.nextFloat() < reactChance) {
                botCurrentInput = if (Random.nextBoolean()) FighterInput(jump = true) else FighterInput(block = true)
                return botCurrentInput
            }
        }

        // Lepas Kuasa Khas bila penuh!
        if (bot.energy >= 100f && dist in 160f..780f) {
            val fireChance = when (difficulty) {
                BotDifficulty.EASY -> 0.45f
                BotDifficulty.MEDIUM -> 0.75f
                BotDifficulty.HARD -> 0.95f
            }
            if (Random.nextFloat() < fireChance) {
                botCurrentInput = FighterInput(special = true)
                return botCurrentInput
            }
        }

        // Tepis jika pemain sedang menyerang jarak dekat
        val playerAttacking = player.action == FighterAction.PUNCH || player.action == FighterAction.KICK
        if (playerAttacking && dist < 155f) {
            val blockChance = when (difficulty) {
                BotDifficulty.EASY -> 0.18f
                BotDifficulty.MEDIUM -> 0.45f
                BotDifficulty.HARD -> 0.72f
            }
            if (Random.nextFloat() < blockChance) {
                botCurrentInput = FighterInput(block = true)
                return botCurrentInput
            }
        }

        // Serang bila dalam jarak sesuai
        if (dist < 130f) {
            val roll = Random.nextFloat()
            botCurrentInput = when {
                roll < 0.42f -> FighterInput(punch = true)
                roll < 0.78f -> FighterInput(kick = true)
                roll < 0.90f -> FighterInput(block = true)
                else -> FighterInput(left = dx > 0f, right = dx < 0f, jump = true)
            }
            return botCurrentInput
        }

        // Kejar pemain
        val moveLeft = dx < -105f
        val moveRight = dx > 105f
        val randomJump = Random.nextFloat() < (if (difficulty == BotDifficulty.HARD) 0.14f else 0.08f)
        botCurrentInput = FighterInput(left = moveLeft, right = moveRight, jump = randomJump)
        return botCurrentInput
    }

    private fun spawnBurstSparks(x: Float, y: Float, color: Color, count: Int, out: MutableList<HitSpark>) {
        repeat(count) {
            val angle = Random.nextDouble(0.0, 2.0 * PI)
            val speed = Random.nextFloat() * 340f + 90f
            val life = Random.nextFloat() * 0.22f + 0.14f
            out.add(
                HitSpark(
                    x = x,
                    y = y,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    color = color,
                    radius = Random.nextFloat() * 7f + 4f,
                    life = life,
                    maxLife = life
                )
            )
        }
    }

    private fun spawnExplosionSparks(x: Float, y: Float, color: Color, out: MutableList<HitSpark>) {
        spawnBurstSparks(x, y, color, 18, out)
        spawnBurstSparks(x, y, Color(0xFFFFFFFF), 10, out)
    }

    private fun updateSparks(sparks: List<HitSpark>, dt: Float): List<HitSpark> {
        if (sparks.isEmpty()) return emptyList()
        val list = ArrayList<HitSpark>(sparks.size)
        for (s in sparks) {
            val nextLife = s.life - dt
            if (nextLife > 0f) {
                list.add(
                    s.copy(
                        x = s.x + s.vx * dt,
                        y = s.y + s.vy * dt,
                        vy = s.vy + 420f * dt,
                        life = nextLife
                    )
                )
            }
        }
        return list
    }

    private fun saveMatchHistory(
        p1Name: String,
        p2Label: String,
        p1Wins: Int,
        p2Wins: Int,
        totalHits: Int,
        arenaLabel: String
    ) {
        if (recordSavedForMatch) return
        recordSavedForMatch = true
        val resultText = if (p1Wins > p2Wins) {
            "$p1Name Menang ($p1Wins - $p2Wins) • $arenaLabel"
        } else {
            "$p2Label Menang ($p2Wins - $p1Wins) • $arenaLabel"
        }
        prefs.addMatchRecord(
            MatchRecord(
                id = System.currentTimeMillis(),
                gameType = GameTypes.STICKMAN,
                whiteName = p1Name,
                blackName = p2Label,
                resultText = resultText,
                totalMoves = totalHits,
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
