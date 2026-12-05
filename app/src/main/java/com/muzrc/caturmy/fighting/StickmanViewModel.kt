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
        const val WORLD_W = 1000f
        const val FIGHTER_HEIGHT = 220f // Unit tinggi maya untuk kiraan lompat, jarak & hitbox seragam
        private const val GRAVITY = 2200f
        private const val JUMP_VEL = 790f
        private const val MOVE_SPEED = 325f
        private const val ORB_SPEED = 720f
    }

    private enum class BotTactic {
        APPROACH,
        RETREAT,
        FOOTSIES,
        DEFEND,
        COMBO_KICK_NEXT
    }

    private val prefs = AppPreferences(application)
    private val soundEngine = ChessSoundEngine(application)

    private var p1Input = FighterInput()
    private var p2Input = FighterInput()

    // Negeri taktikal Bot supaya tidak maju tumbuk membuta tuli
    private var botTactic = BotTactic.FOOTSIES
    private var botDecisionTimer = 0f
    private var botTacticTimer = 0f
    private var botAttackCooldown = 0f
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
        resetBotBrain()
        roundTransitionTimer = 0f
        recordSavedForMatch = false

        _uiState.update { state ->
            state.copy(
                p1 = createFreshFighter(1, 250f, 1, Color(0xFF00E5FF)),
                p2 = createFreshFighter(2, 750f, -1, Color(0xFFFF3D57)),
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
        resetBotBrain()
        roundTransitionTimer = 0f
        _uiState.update { state ->
            state.copy(
                p1 = createFreshFighter(1, 250f, 1, Color(0xFF00E5FF)),
                p2 = createFreshFighter(2, 750f, -1, Color(0xFFFF3D57)),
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

    private fun resetBotBrain() {
        botTactic = BotTactic.FOOTSIES
        botDecisionTimer = 0.2f
        botTacticTimer = 0.6f
        botAttackCooldown = 0.35f
        botCurrentInput = FighterInput()
    }

    private fun createFreshFighter(id: Int, startX: Float, facing: Int, color: Color): FighterState {
        return FighterState(
            id = id,
            x = startX,
            y = 0f,
            facing = facing,
            hp = 100,
            energy = 25f,
            action = FighterAction.IDLE,
            idlePhase = if (id == 1) 0f else 1.7f,
            pose = FighterPose(),
            color = color
        )
    }

    fun stepFrame(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0.001f, 0.04f)
        val cur = _uiState.value
        val settings = prefs.loadSettings()

        val nextTime = cur.timeSec + dt
        val updatedSparks = updateSparks(cur.sparks, dt)
        val nextShake = (cur.screenShake - dt * 32f).coerceAtLeast(0f)
        val nextBannerTimer = (cur.bannerTimer - dt).coerceAtLeast(0f)
        val nextBannerText = if (nextBannerTimer <= 0f && !cur.isRoundOver && !cur.isMatchOver) null else cur.bannerText

        if (cur.isMatchOver) {
            _uiState.update { it.copy(sparks = updatedSparks, screenShake = nextShake, timeSec = nextTime) }
            return
        }

        if (cur.isRoundOver) {
            roundTransitionTimer -= dt
            _uiState.update { it.copy(sparks = updatedSparks, screenShake = nextShake, timeSec = nextTime) }
            if (roundTransitionTimer <= 0f) {
                startNextRound(cur.roundNumber + 1)
            }
            return
        }

        val activeP2Input = if (cur.vsBot) {
            computeTacticalBotInput(cur.p2, cur.p1, cur.orbs, cur.botDifficulty, dt)
        } else {
            p2Input
        }

        val spawnedOrbs = mutableListOf<EnergyOrb>()
        val spawnedSparks = mutableListOf<HitSpark>()
        var shakeImpulse = 0f
        var hitsAdded = 0

        var f1 = stepFighter(cur.p1, cur.p2, p1Input, dt, settings.soundEnabled, settings.vibrationEnabled, spawnedOrbs, spawnedSparks)
        var f2 = stepFighter(cur.p2, cur.p1, activeP2Input, dt, settings.soundEnabled, settings.vibrationEnabled, spawnedOrbs, spawnedSparks)

        // Halang watak bertindih rapat
        val minDist = 86f
        val dx = f2.x - f1.x
        if (abs(dx) < minDist && abs(f1.y - f2.y) < 125f) {
            val push = (minDist - abs(dx)) / 2f
            if (dx >= 0f) {
                f1 = f1.copy(x = (f1.x - push).coerceIn(80f, WORLD_W - 80f))
                f2 = f2.copy(x = (f2.x + push).coerceIn(80f, WORLD_W - 80f))
            } else {
                f1 = f1.copy(x = (f1.x + push).coerceIn(80f, WORLD_W - 80f))
                f2 = f2.copy(x = (f2.x - push).coerceIn(80f, WORLD_W - 80f))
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

        // Bebola Kuasa Khas (y = ketinggian dari lantai)
        val survivingOrbs = mutableListOf<EnergyOrb>()
        for (orb in (cur.orbs + spawnedOrbs)) {
            val nx = orb.x + orb.vx * dt
            val nLife = orb.life - dt
            if (nx < -50f || nx > WORLD_W + 50f || nLife <= 0f) continue

            if (Random.nextFloat() < 0.65f) {
                spawnedSparks.add(
                    HitSpark(
                        x = nx,
                        y = orb.y + Random.nextFloat() * 20f - 10f,
                        vx = -orb.vx * 0.14f,
                        vy = Random.nextFloat() * 55f - 27f,
                        color = orb.color,
                        radius = Random.nextFloat() * 6f + 4f,
                        life = 0.22f,
                        maxLife = 0.22f
                    )
                )
            }

            val target = if (orb.ownerId == 1) f2 else f1
            val targetMidY = target.y + FIGHTER_HEIGHT * 0.52f
            val hitOrb = abs(nx - target.x) < 62f && abs(orb.y - targetMidY) < FIGHTER_HEIGHT * 0.48f

            if (hitOrb) {
                val blocked = target.action == FighterAction.BLOCK
                val dmg = if (blocked) 7 else 24
                val knockDir = if (orb.vx >= 0f) 1f else -1f
                val updatedTarget = target.copy(
                    hp = (target.hp - dmg).coerceAtLeast(0),
                    energy = (target.energy + 12f).coerceAtMost(100f),
                    vx = knockDir * (if (blocked) 220f else 520f),
                    vy = if (blocked) target.vy else 300f,
                    action = if (blocked) FighterAction.BLOCK else FighterAction.HURT,
                    actionTimer = if (blocked) 0.18f else 0.34f,
                    actionDuration = if (blocked) 0.18f else 0.34f,
                    hurtFlash = 0.24f
                )
                if (orb.ownerId == 1) f2 = updatedTarget else f1 = updatedTarget
                hitsAdded++
                shakeImpulse = maxOf(shakeImpulse, if (blocked) 6f else 18f)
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

            if (f1.hp <= 0) f1 = f1.copy(action = FighterAction.KO, vx = -f1.facing * 240f)
            if (f2.hp <= 0) f2 = f2.copy(action = FighterAction.KO, vx = -f2.facing * 240f)

            val matchOver = newP1Wins >= 2 || newP2Wins >= 2
            val p2Label = if (cur.vsBot) "Bot (${cur.botDifficulty.labelBm})" else cur.p2Name
            val banner = when {
                matchOver && newP1Wins >= 2 -> "K.O.! ${cur.p1Name} JUARA!"
                matchOver && newP2Wins >= 2 -> "K.O.! $p2Label JUARA!"
                p1WonRound -> "K.O.! ${cur.p1Name} Menang R${cur.roundNumber}"
                p2WonRound -> "K.O.! $p2Label Menang R${cur.roundNumber}"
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
                    timeSec = nextTime,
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
                timeSec = nextTime,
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
        var energy = (f.energy + dt * 5.0f).coerceAtMost(100f)
        var action = f.action
        var actionTimer = (f.actionTimer - dt).coerceAtLeast(0f)
        var actionDuration = f.actionDuration
        var hasHit = f.hasHitThisAction
        var walkPhase = f.walkPhase
        val idlePhase = f.idlePhase + dt * 4.2f
        val hurtFlash = (f.hurtFlash - dt).coerceAtLeast(0f)
        var slashAlpha = (f.slashAlpha - dt * 5.2f).coerceAtLeast(0f)
        var slashIsKick = f.slashIsKick

        val wasAirborne = y > 4f
        val lockedInAction = action in listOf(
            FighterAction.PUNCH,
            FighterAction.KICK,
            FighterAction.SPECIAL,
            FighterAction.HURT
        ) && actionTimer > 0f

        if (!lockedInAction) {
            hasHit = false
            facing = if (opponent.x >= x) 1 else -1

            when {
                input.special && energy >= 100f -> {
                    action = FighterAction.SPECIAL
                    actionDuration = 0.40f
                    actionTimer = actionDuration
                    energy = 0f
                    vx = -facing * 45f
                    val orbX = x + facing * 68f
                    val orbY = y + FIGHTER_HEIGHT * 0.56f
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
                    spawnBurstSparks(orbX, orbY, f.color, 12, outSparks)
                    soundEngine.playSpecialFire(soundOn, vibOn)
                }
                input.kick -> {
                    action = FighterAction.KICK
                    actionDuration = 0.38f
                    actionTimer = actionDuration
                    vx = facing * 135f
                    slashAlpha = 1f
                    slashIsKick = true
                    soundEngine.playFightWhoosh(soundOn)
                }
                input.punch -> {
                    action = FighterAction.PUNCH
                    actionDuration = 0.27f
                    actionTimer = actionDuration
                    vx = facing * 95f
                    slashAlpha = 0.9f
                    slashIsKick = false
                    soundEngine.playFightWhoosh(soundOn)
                }
                input.block -> {
                    action = FighterAction.BLOCK
                    vx *= (1f - dt * 10f).coerceIn(0f, 1f)
                }
                else -> {
                    val moveDir = (if (input.right) 1f else 0f) - (if (input.left) 1f else 0f)
                    val targetVx = moveDir * MOVE_SPEED
                    // Pecutan & brek lembut supaya pergerakan rasa licin
                    vx += (targetVx - vx) * (dt * 14f).coerceIn(0f, 1f)

                    if (abs(moveDir) > 0.1f) {
                        val walkingForward = (moveDir * facing) > 0f
                        walkPhase += dt * (if (walkingForward) 12.5f else -10.5f)
                        action = if (y > 2f) FighterAction.JUMP else FighterAction.WALK
                        if (y <= 1f && Random.nextFloat() < 0.12f) {
                            spawnDustPuff(x, outSparks, 1)
                        }
                    } else {
                        action = if (y > 2f) FighterAction.JUMP else FighterAction.IDLE
                    }
                }
            }

            if (input.jump && y <= 1f && action != FighterAction.BLOCK && action != FighterAction.SPECIAL) {
                vy = JUMP_VEL
                action = FighterAction.JUMP
                spawnDustPuff(x, outSparks, 5)
            }
        } else {
            vx *= (1f - dt * 7.2f).coerceIn(0f, 1f)
            if (actionTimer <= 0f) {
                action = if (y > 2f) FighterAction.JUMP else FighterAction.IDLE
            }
        }

        x = (x + vx * dt).coerceIn(80f, WORLD_W - 80f)
        vy -= GRAVITY * dt
        y += vy * dt
        if (y <= 0f) {
            if (wasAirborne) {
                spawnDustPuff(x, outSparks, 6)
            }
            y = 0f
            vy = 0f
            if (action == FighterAction.JUMP) {
                action = FighterAction.IDLE
            }
        }

        // Kira gaya sasaran & interpolasi lembut (lerp) untuk animasi sendi licin 60fps
        val progress = if (actionDuration > 0f) (1f - (actionTimer / actionDuration)).coerceIn(0f, 1f) else 0f
        val targetPose = computeTargetPose(action, progress, walkPhase, idlePhase, vy)
        val blendSpeed = when (action) {
            FighterAction.PUNCH, FighterAction.KICK, FighterAction.SPECIAL -> 28f
            FighterAction.HURT -> 24f
            else -> 16f
        }
        val smoothPose = lerpPose(f.pose, targetPose, (dt * blendSpeed).coerceIn(0f, 1f))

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
            idlePhase = idlePhase,
            hurtFlash = hurtFlash,
            slashAlpha = slashAlpha,
            slashIsKick = slashIsKick,
            pose = smoothPose
        )
    }

    private fun computeTargetPose(
        action: FighterAction,
        p: Float,
        walkPhase: Float,
        idlePhase: Float,
        vy: Float
    ): FighterPose {
        val breath = sin(idlePhase)
        return when (action) {
            FighterAction.IDLE -> FighterPose(
                torsoLean = 10f + breath * 2f,
                hipDrop = 0.055f + breath * 0.012f,
                frontUpperArm = 46f + breath * 4f,
                frontForearm = 118f + breath * 5f,
                backUpperArm = -16f - breath * 3f,
                backForearm = 76f + breath * 4f,
                frontThigh = 28f,
                frontShin = -18f,
                backThigh = -26f,
                backShin = -20f,
                headTilt = 4f
            )
            FighterAction.WALK -> {
                val s = sin(walkPhase)
                val c = cos(walkPhase)
                FighterPose(
                    torsoLean = 14f,
                    hipDrop = 0.05f + abs(c) * 0.025f,
                    frontUpperArm = 36f - s * 28f,
                    frontForearm = 105f - s * 14f,
                    backUpperArm = -14f + s * 28f,
                    backForearm = 80f + s * 14f,
                    frontThigh = 6f + s * 38f,
                    frontShin = -24f - maxOf(0f, -s) * 32f,
                    backThigh = 6f - s * 38f,
                    backShin = -24f - maxOf(0f, s) * 32f,
                    headTilt = 6f
                )
            }
            FighterAction.JUMP -> {
                val rising = vy > 0f
                FighterPose(
                    torsoLean = if (rising) 16f else 8f,
                    hipDrop = 0.02f,
                    frontUpperArm = if (rising) 75f else 48f,
                    frontForearm = 128f,
                    backUpperArm = -38f,
                    backForearm = 44f,
                    frontThigh = if (rising) 62f else 38f,
                    frontShin = if (rising) -64f else -32f,
                    backThigh = if (rising) -12f else -28f,
                    backShin = -56f,
                    headTilt = if (rising) -6f else 8f
                )
            }
            FighterAction.PUNCH -> when {
                // Fasa 1: Tarik bahu (wind-up)
                p < 0.25f -> FighterPose(
                    torsoLean = -4f,
                    hipDrop = 0.07f,
                    frontUpperArm = -18f,
                    frontForearm = 76f,
                    backUpperArm = 40f,
                    backForearm = 112f,
                    frontThigh = 32f,
                    frontShin = -22f,
                    backThigh = -30f,
                    backShin = -18f,
                    headTilt = 2f
                )
                // Fasa 2: Hentam tumbukan penuh
                p < 0.72f -> FighterPose(
                    torsoLean = 24f,
                    hipDrop = 0.08f,
                    frontUpperArm = 92f,
                    frontForearm = 96f,
                    backUpperArm = -42f,
                    backForearm = 52f,
                    frontThigh = 38f,
                    frontShin = -24f,
                    backThigh = -34f,
                    backShin = -16f,
                    headTilt = 10f
                )
                // Fasa 3: Tarik balik
                else -> FighterPose(
                    torsoLean = 12f,
                    hipDrop = 0.06f,
                    frontUpperArm = 54f,
                    frontForearm = 114f,
                    backUpperArm = -22f,
                    backForearm = 72f,
                    frontThigh = 28f,
                    frontShin = -18f,
                    backThigh = -26f,
                    backShin = -18f
                )
            }
            FighterAction.KICK -> when {
                // Fasa 1: Angkat lutut
                p < 0.24f -> FighterPose(
                    torsoLean = -10f,
                    hipDrop = 0.05f,
                    frontUpperArm = 30f,
                    frontForearm = 104f,
                    backUpperArm = -30f,
                    backForearm = 62f,
                    frontThigh = 78f,
                    frontShin = -42f,
                    backThigh = -8f,
                    backShin = -12f,
                    headTilt = -4f
                )
                // Fasa 2: Tendangan tinggi padu
                p < 0.72f -> FighterPose(
                    torsoLean = -24f,
                    hipDrop = 0.04f,
                    frontUpperArm = 22f,
                    frontForearm = 98f,
                    backUpperArm = -46f,
                    backForearm = 30f,
                    frontThigh = 104f,
                    frontShin = 102f,
                    backThigh = -12f,
                    backShin = -8f,
                    headTilt = -10f
                )
                // Fasa 3: Turun kaki
                else -> FighterPose(
                    torsoLean = 4f,
                    hipDrop = 0.06f,
                    frontUpperArm = 40f,
                    frontForearm = 110f,
                    backUpperArm = -22f,
                    backForearm = 70f,
                    frontThigh = 36f,
                    frontShin = -22f,
                    backThigh = -22f,
                    backShin = -16f
                )
            }
            FighterAction.BLOCK -> FighterPose(
                torsoLean = -6f,
                hipDrop = 0.095f,
                frontUpperArm = 58f,
                frontForearm = 148f,
                backUpperArm = 46f,
                backForearm = 142f,
                frontThigh = 32f,
                frontShin = -24f,
                backThigh = -30f,
                backShin = -24f,
                headTilt = 10f
            )
            FighterAction.SPECIAL -> FighterPose(
                torsoLean = 26f,
                hipDrop = 0.095f,
                frontUpperArm = 86f,
                frontForearm = 92f,
                backUpperArm = 74f,
                backForearm = 86f,
                frontThigh = 42f,
                frontShin = -28f,
                backThigh = -38f,
                backShin = -14f,
                headTilt = 8f
            )
            FighterAction.HURT -> FighterPose(
                torsoLean = -28f,
                hipDrop = 0.06f,
                frontUpperArm = 18f,
                frontForearm = 52f,
                backUpperArm = -56f,
                backForearm = -24f,
                frontThigh = 16f,
                frontShin = -24f,
                backThigh = -34f,
                backShin = -28f,
                headTilt = -22f
            )
            FighterAction.KO -> FighterPose(
                torsoLean = -86f,
                hipDrop = 0.40f,
                frontUpperArm = -65f,
                frontForearm = -50f,
                backUpperArm = -110f,
                backForearm = -95f,
                frontThigh = 78f,
                frontShin = 62f,
                backThigh = 66f,
                backShin = 54f,
                headTilt = -30f
            )
        }
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    private fun lerpPose(a: FighterPose, b: FighterPose, t: Float): FighterPose {
        return FighterPose(
            torsoLean = lerp(a.torsoLean, b.torsoLean, t),
            hipDrop = lerp(a.hipDrop, b.hipDrop, t),
            frontUpperArm = lerp(a.frontUpperArm, b.frontUpperArm, t),
            frontForearm = lerp(a.frontForearm, b.frontForearm, t),
            backUpperArm = lerp(a.backUpperArm, b.backUpperArm, t),
            backForearm = lerp(a.backForearm, b.backForearm, t),
            frontThigh = lerp(a.frontThigh, b.frontThigh, t),
            frontShin = lerp(a.frontShin, b.frontShin, t),
            backThigh = lerp(a.backThigh, b.backThigh, t),
            backShin = lerp(a.backShin, b.backShin, t),
            headTilt = lerp(a.headTilt, b.headTilt, t)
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

        val progress = if (attacker.actionDuration > 0f) {
            1f - (attacker.actionTimer / attacker.actionDuration)
        } else 0f
        if (progress !in 0.28f..0.72f) return Triple(attacker, defender, 0f)

        val isKick = attacker.action == FighterAction.KICK
        val range = if (isKick) 148f else 122f
        val dx = defender.x - attacker.x
        val inFront = (attacker.facing == 1 && dx in -10f..range) || (attacker.facing == -1 && dx in -range..10f)
        val verticalOverlap = abs(attacker.y - defender.y) < 115f

        if (!inFront || !verticalOverlap) return Triple(attacker, defender, 0f)

        val blocked = defender.action == FighterAction.BLOCK
        val damage = when {
            blocked && isKick -> 3
            blocked -> 2
            isKick -> 14
            else -> 9
        }

        val hitX = (attacker.x + defender.x) / 2f + attacker.facing * 20f
        val hitY = defender.y + FIGHTER_HEIGHT * (if (isKick) 0.50f else 0.68f)

        val updatedAttacker = attacker.copy(
            hasHitThisAction = true,
            energy = (attacker.energy + if (isKick) 18f else 13f).coerceAtMost(100f)
        )

        val updatedDefender = defender.copy(
            hp = (defender.hp - damage).coerceAtLeast(0),
            energy = (defender.energy + if (blocked) 14f else 9f).coerceAtMost(100f),
            vx = attacker.facing * (if (blocked) 160f else if (isKick) 410f else 245f),
            vy = if (!blocked && isKick) 210f else defender.vy,
            action = if (blocked) FighterAction.BLOCK else FighterAction.HURT,
            actionTimer = if (blocked) 0.16f else if (isKick) 0.28f else 0.20f,
            actionDuration = if (blocked) 0.16f else if (isKick) 0.28f else 0.20f,
            hurtFlash = if (blocked) 0.10f else 0.22f
        )

        if (blocked) {
            soundEngine.playFightBlock(soundOn, vibOn)
            spawnBurstSparks(hitX, hitY, Color(0xFFFFFFFF), 8, outSparks)
        } else {
            soundEngine.playFightHit(heavy = isKick, soundEnabled = soundOn, vibrationEnabled = vibOn)
            spawnBurstSparks(hitX, hitY, Color(0xFFFFD54F), if (isKick) 15 else 10, outSparks)
            if (isKick) spawnDustPuff(defender.x, outSparks, 5)
        }

        val shake = when {
            blocked -> 3f
            isKick -> 11f
            else -> 6f
        }
        return Triple(updatedAttacker, updatedDefender, shake)
    }

    /**
     * Bot AI Taktikal: jaga jarak (footsies), undur lepas serang, tepis serangan pemain,
     * lompat elak kuasa khas, dan buat kombo tumbuk -> tendang.
     */
    private fun computeTacticalBotInput(
        bot: FighterState,
        player: FighterState,
        orbs: List<EnergyOrb>,
        difficulty: BotDifficulty,
        dt: Float
    ): FighterInput {
        botAttackCooldown = (botAttackCooldown - dt).coerceAtLeast(0f)
        botTacticTimer = (botTacticTimer - dt).coerceAtLeast(0f)
        botDecisionTimer -= dt
        if (botDecisionTimer > 0f) return botCurrentInput

        botDecisionTimer = when (difficulty) {
            BotDifficulty.EASY -> Random.nextFloat() * 0.22f + 0.22f
            BotDifficulty.MEDIUM -> Random.nextFloat() * 0.13f + 0.11f
            BotDifficulty.HARD -> Random.nextFloat() * 0.07f + 0.05f
        }

        val dx = player.x - bot.x
        val dist = abs(dx)
        val towardsLeft = dx < 0f
        val towardsRight = dx > 0f

        // 1. Reaksi segera terhadap bebola Kuasa Khas lawan yang sedang datang
        val incomingOrb = orbs.firstOrNull { it.ownerId == 1 && abs(it.x - bot.x) < 280f }
        if (incomingOrb != null) {
            val reactChance = when (difficulty) {
                BotDifficulty.EASY -> 0.35f
                BotDifficulty.MEDIUM -> 0.70f
                BotDifficulty.HARD -> 0.92f
            }
            if (Random.nextFloat() < reactChance) {
                botCurrentInput = if (bot.y <= 1f && Random.nextFloat() < 0.72f) {
                    FighterInput(jump = true, left = !towardsLeft, right = !towardsRight)
                } else {
                    FighterInput(block = true)
                }
                return botCurrentInput
            }
        }

        // 2. Jika pemain sedang menghayun pukulan di jarak dekat -> tepis atau lompat undur
        val playerAttacking = player.action == FighterAction.PUNCH || player.action == FighterAction.KICK
        if (playerAttacking && dist < 160f) {
            val defendChance = when (difficulty) {
                BotDifficulty.EASY -> 0.25f
                BotDifficulty.MEDIUM -> 0.55f
                BotDifficulty.HARD -> 0.80f
            }
            if (Random.nextFloat() < defendChance) {
                botTactic = BotTactic.DEFEND
                botTacticTimer = 0.28f
                botCurrentInput = if (Random.nextFloat() < 0.75f) {
                    FighterInput(block = true)
                } else {
                    FighterInput(left = !towardsLeft, right = !towardsRight, jump = true)
                }
                return botCurrentInput
            }
        }

        // 3. Sambung kombo Tumbuk -> Tendang (untuk Sederhana & Susah)
        if (botTactic == BotTactic.COMBO_KICK_NEXT && dist < 150f && bot.action != FighterAction.PUNCH) {
            botTactic = BotTactic.RETREAT
            botTacticTimer = 0.45f
            botAttackCooldown = when (difficulty) {
                BotDifficulty.EASY -> 0.75f
                BotDifficulty.MEDIUM -> 0.45f
                BotDifficulty.HARD -> 0.26f
            }
            botCurrentInput = FighterInput(kick = true)
            return botCurrentInput
        }

        // 4. Lepas Kuasa Khas bila penuh di jarak selesa
        if (bot.energy >= 100f && dist in 190f..780f && botAttackCooldown <= 0f) {
            val fireChance = when (difficulty) {
                BotDifficulty.EASY -> 0.45f
                BotDifficulty.MEDIUM -> 0.78f
                BotDifficulty.HARD -> 0.94f
            }
            if (Random.nextFloat() < fireChance) {
                botTactic = BotTactic.RETREAT
                botTacticTimer = 0.45f
                botAttackCooldown = 0.60f
                botCurrentInput = FighterInput(special = true)
                return botCurrentInput
            }
        }

        // 5. Tukar taktik secara semula jadi bila pemasa taktik tamat
        if (botTacticTimer <= 0f) {
            val lowHp = bot.hp < 35
            val r = Random.nextFloat()
            botTactic = when {
                dist < 145f && r < (if (lowHp) 0.55f else 0.38f) -> BotTactic.RETREAT
                dist > 340f -> BotTactic.APPROACH
                r < 0.48f -> BotTactic.APPROACH
                r < 0.78f -> BotTactic.FOOTSIES
                else -> BotTactic.RETREAT
            }
            botTacticTimer = Random.nextFloat() * 0.55f + 0.35f
        }

        // 6. Serang bila dalam jarak & cooldown sedia (tidak spam tanpa henti!)
        if (dist < 142f && botAttackCooldown <= 0f && botTactic != BotTactic.RETREAT) {
            val atkRoll = Random.nextFloat()
            val comboChance = when (difficulty) {
                BotDifficulty.EASY -> 0.10f
                BotDifficulty.MEDIUM -> 0.42f
                BotDifficulty.HARD -> 0.72f
            }

            if (atkRoll < 0.46f) {
                if (Random.nextFloat() < comboChance) {
                    botTactic = BotTactic.COMBO_KICK_NEXT
                } else {
                    botTactic = BotTactic.RETREAT
                    botTacticTimer = 0.42f
                }
                botAttackCooldown = when (difficulty) {
                    BotDifficulty.EASY -> 0.70f
                    BotDifficulty.MEDIUM -> 0.42f
                    BotDifficulty.HARD -> 0.24f
                }
                botCurrentInput = FighterInput(punch = true)
                return botCurrentInput
            } else if (atkRoll < 0.80f) {
                botTactic = BotTactic.RETREAT
                botTacticTimer = 0.48f
                botAttackCooldown = when (difficulty) {
                    BotDifficulty.EASY -> 0.80f
                    BotDifficulty.MEDIUM -> 0.50f
                    BotDifficulty.HARD -> 0.30f
                }
                botCurrentInput = FighterInput(kick = true)
                return botCurrentInput
            } else {
                botTactic = BotTactic.RETREAT
                botTacticTimer = 0.36f
                botCurrentInput = FighterInput(block = true)
                return botCurrentInput
            }
        }

        // 7. Laksana pergerakan mengikut taktik semasa
        botCurrentInput = when (botTactic) {
            BotTactic.APPROACH -> {
                val jumpIn = dist in 170f..270f && Random.nextFloat() < 0.14f
                FighterInput(left = towardsLeft, right = towardsRight, jump = jumpIn)
            }
            BotTactic.RETREAT -> {
                val nearEdge = bot.x < 140f || bot.x > WORLD_W - 140f
                if (nearEdge) {
                    // Jangan tersepit di bucu — lompat melepasi pemain!
                    FighterInput(left = towardsLeft, right = towardsRight, jump = true)
                } else {
                    FighterInput(left = !towardsLeft, right = !towardsRight)
                }
            }
            BotTactic.FOOTSIES -> {
                when {
                    dist < 185f -> FighterInput(left = !towardsLeft, right = !towardsRight)
                    dist > 250f -> FighterInput(left = towardsLeft, right = towardsRight)
                    else -> FighterInput() // Jaga jarak tenang
                }
            }
            BotTactic.DEFEND -> FighterInput(block = true)
            BotTactic.COMBO_KICK_NEXT -> FighterInput(left = towardsLeft, right = towardsRight)
        }
        return botCurrentInput
    }

    private fun spawnBurstSparks(x: Float, y: Float, color: Color, count: Int, out: MutableList<HitSpark>) {
        repeat(count) {
            val angle = Random.nextDouble(0.0, 2.0 * PI)
            val speed = Random.nextFloat() * 340f + 95f
            val life = Random.nextFloat() * 0.22f + 0.14f
            out.add(
                HitSpark(
                    x = x,
                    y = y,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    color = color,
                    radius = Random.nextFloat() * 6.5f + 3.5f,
                    life = life,
                    maxLife = life,
                    isDust = false
                )
            )
        }
    }

    private fun spawnDustPuff(x: Float, out: MutableList<HitSpark>, count: Int) {
        repeat(count) {
            val life = Random.nextFloat() * 0.25f + 0.18f
            out.add(
                HitSpark(
                    x = x + Random.nextFloat() * 36f - 18f,
                    y = Random.nextFloat() * 14f + 4f,
                    vx = Random.nextFloat() * 140f - 70f,
                    vy = Random.nextFloat() * 90f + 25f,
                    color = Color(0xFFD7CCC8),
                    radius = Random.nextFloat() * 8f + 5f,
                    life = life,
                    maxLife = life,
                    isDust = true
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
                val gravity = if (s.isDust) 120f else -420f
                list.add(
                    s.copy(
                        x = s.x + s.vx * dt,
                        y = (s.y + s.vy * dt).coerceAtLeast(0f),
                        vy = s.vy + gravity * dt,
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
