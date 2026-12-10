package com.muzrc.caturmy.mario

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.random.Random

internal data class BossHitFeedback(
    val boss: MarioBossState,
    val hitAccepted: Boolean,
    val enteredPhase2: Boolean = false,
    val defeatedNow: Boolean = false,
    val scoreDelta: Int = 0,
    val banner: String? = null
)

internal data class BossStepResult(
    val boss: MarioBossState,
    val projectiles: List<MarioBossProjectile>,
    val player: MarioPlayerState,
    val scoreDelta: Int = 0,
    val banner: String? = null,
    val bannerTimer: Float = 0f,
    val playBossRoar: Boolean = false,
    val playBossHit: Boolean = false,
    val playBossDefeat: Boolean = false,
    val playMarioStomp: Boolean = false,
    val playMarioHurt: Boolean = false,
    val marioDied: Boolean = false
)

internal object MarioBossEngine {

    private const val BOSS_GRAVITY = 36.0f
    private const val BOSS_MAX_FALL = 16.5f

    fun createInitialState(def: MarioBossDef, difficulty: MarioDifficulty): MarioBossState {
        val scaledHp = (def.maxHp * difficulty.bossHpMult).roundToInt().coerceAtLeast(6)
        val h = if (def.isBigBoss) 2.35f else 1.95f
        val y = (MarioLevels.ROWS - 2).toFloat() - h
        return MarioBossState(
            def = def,
            x = def.spawnCol.toFloat(),
            y = y,
            vx = -2.6f,
            vy = 0f,
            hp = scaledHp,
            maxHp = scaledHp,
            facingRight = false,
            activated = false,
            enraged = false,
            action = BossActionState.PATROL,
            attackCooldown = 1.5f
        )
    }

    fun rescaleForDifficulty(boss: MarioBossState, newDifficulty: MarioDifficulty): MarioBossState {
        if (boss.isDefeated) return boss
        val newMax = (boss.def.maxHp * newDifficulty.bossHpMult).roundToInt().coerceAtLeast(6)
        val ratio = if (boss.maxHp > 0) boss.hp.toFloat() / boss.maxHp.toFloat() else 1f
        val newHp = (newMax * ratio).roundToInt().coerceIn(1, newMax)
        return boss.copy(hp = newHp, maxHp = newMax)
    }

    /**
     * Kerosakan daripada Bebola Api Mario (1 HP, kebal 0.40s supaya Fire Mario seimbang).
     */
    fun applyFireballHit(
        boss: MarioBossState,
        particles: MutableList<MarioParticle>
    ): BossHitFeedback {
        if (!boss.activated || boss.isDefeated) {
            return BossHitFeedback(boss = boss, hitAccepted = false)
        }
        if (boss.hurtInvulnTimer > 0f) {
            spawnSparks(boss.x + boss.width * 0.5f, boss.y + boss.height * 0.45f, 0xFFFFF59D, 4, particles)
            return BossHitFeedback(boss = boss, hitAccepted = true)
        }
        return applyDamage(
            boss = boss,
            damage = 1,
            invulnDuration = 0.40f,
            popupColor = 0xFFFFAB40,
            particles = particles
        )
    }

    private fun applyDamage(
        boss: MarioBossState,
        damage: Int,
        invulnDuration: Float,
        popupColor: Long,
        particles: MutableList<MarioParticle>
    ): BossHitFeedback {
        val nextHp = (boss.hp - damage).coerceAtLeast(0)
        val cx = boss.x + boss.width * 0.5f
        val cy = boss.y + boss.height * 0.35f

        particles.add(
            MarioParticle(
                x = cx,
                y = boss.y - 0.15f,
                vx = 0f,
                vy = -2.4f,
                colorArgb = popupColor,
                size = 0.26f,
                life = 0.70f,
                maxLife = 0.70f,
                textPopup = "-$damage HP"
            )
        )
        spawnSparks(cx, cy, boss.def.accentColorArgb, 10, particles)

        if (nextHp <= 0) {
            val bonus = if (boss.def.isBigBoss) 5000 else 3000
            spawnSparks(cx, cy, 0xFFFFD54F, 24, particles)
            particles.add(
                MarioParticle(
                    x = cx,
                    y = boss.y - 0.4f,
                    vx = 0f,
                    vy = -2.0f,
                    colorArgb = 0xFFFFD54F,
                    size = 0.34f,
                    life = 1.5f,
                    maxLife = 1.5f,
                    textPopup = "+$bonus!"
                )
            )
            return BossHitFeedback(
                boss = boss.copy(
                    hp = 0,
                    vx = 0f,
                    vy = 0f,
                    action = BossActionState.DEFEATED,
                    hurtInvulnTimer = 0f,
                    defeatTimer = 0f
                ),
                hitAccepted = true,
                defeatedNow = true,
                scoreDelta = bonus,
                banner = "${boss.def.name.uppercase()} TUMBANG! LALUAN TERBUKA!"
            )
        }

        val crossedHalf = !boss.enraged && nextHp <= (boss.maxHp / 2)
        val updated = boss.copy(
            hp = nextHp,
            enraged = boss.enraged || crossedHalf,
            hurtInvulnTimer = invulnDuration,
            attackCooldown = if (crossedHalf) 0.65f else boss.attackCooldown
        )
        if (crossedHalf) {
            spawnSparks(cx, cy, 0xFFFF1744, 18, particles)
            particles.add(
                MarioParticle(
                    x = cx,
                    y = boss.y - 0.55f,
                    vx = 0f,
                    vy = -2.1f,
                    colorArgb = 0xFFFF5252,
                    size = 0.28f,
                    life = 1.2f,
                    maxLife = 1.2f,
                    textPopup = "MENGAMUK!"
                )
            )
        }
        return BossHitFeedback(
            boss = updated,
            hitAccepted = true,
            enteredPhase2 = crossedHalf,
            scoreDelta = if (damage >= 2) 300 else 100,
            banner = if (crossedHalf) "FASA 2 • ${boss.def.name.uppercase()} MENGAMUK!" else null
        )
    }

    fun step(
        bossIn: MarioBossState,
        projectilesIn: List<MarioBossProjectile>,
        playerIn: MarioPlayerState,
        tiles: List<List<TileType>>,
        difficulty: MarioDifficulty,
        devGodMode: Boolean,
        dt: Float,
        nextId: () -> Long,
        particles: MutableList<MarioParticle>
    ): BossStepResult {
        var boss = bossIn
        var p = playerIn
        var scoreDelta = 0
        var banner: String? = null
        var bannerTimer = 0f
        var playRoar = false
        var playHit = false
        var playDefeat = false
        var playStomp = false
        var playHurt = false
        var marioDied = false

        // 1. Jika bos sudah tumbang -> animasi letupan penamat & kosongkan peluru
        if (boss.isDefeated) {
            val nextDefeatTimer = boss.defeatTimer + dt
            if (nextDefeatTimer < 1.25f && Random.nextFloat() < 0.45f) {
                spawnSparks(
                    boss.x + Random.nextFloat() * boss.width,
                    boss.y + Random.nextFloat() * boss.height,
                    if (Random.nextBoolean()) 0xFFFFD54F else 0xFFFF5252,
                    4,
                    particles
                )
            }
            return BossStepResult(
                boss = boss.copy(defeatTimer = nextDefeatTimer),
                projectiles = emptyList(),
                player = p
            )
        }

        val def = boss.def
        val minX = def.arenaStartCol + 0.4f
        val maxX = def.arenaEndCol - boss.width - 0.4f
        val floorY = (MarioLevels.ROWS - 2).toFloat() - boss.height

        // 2. Pengaktifan arena bila Mario melangkah masuk
        if (!boss.activated) {
            if (p.x + p.width >= def.arenaStartCol + 1.0f) {
                boss = boss.copy(activated = true, attackCooldown = 1.35f)
                playRoar = true
                banner = if (def.isBigBoss) {
                    "BOS BESAR: ${def.name.uppercase()}!"
                } else {
                    "BOS MINI: ${def.name.uppercase()}!"
                }
                bannerTimer = 2.0f
            } else {
                // Bos menunggu perlahan di hujung arena sebelum Mario masuk
                return BossStepResult(
                    boss = boss.copy(animPhase = boss.animPhase + dt * 3.5f),
                    projectiles = projectilesIn,
                    player = p
                )
            }
        }

        // 3. Kemas kini pemasa & kelajuan dinamik bos
        val speedMult = (if (boss.enraged) 1.32f else 1.0f) *
            difficulty.enemySpeedMult *
            (if (def.isBigBoss) 1.08f else 1.0f)

        var bx = boss.x
        var by = boss.y
        var bvx = boss.vx
        var bvy = boss.vy
        var action = boss.action
        var actionTimer = (boss.actionTimer - dt).coerceAtLeast(0f)
        var cooldown = (boss.attackCooldown - dt).coerceAtLeast(0f)
        val nextInvuln = (boss.hurtInvulnTimer - dt).coerceAtLeast(0f)
        val bossCenter = bx + boss.width * 0.5f
        val playerCenter = p.x + p.width * 0.5f
        val dirToPlayer = if (playerCenter >= bossCenter) 1f else -1f
        var facingRight = boss.facingRight
        val nextProjectiles = projectilesIn.toMutableList()

        // 4. Mesin Keadaan AI Bos (3 Corak Serangan: Lompat Hentak, Tembak Peluru, Serbuan Pecut)
        when (action) {
            BossActionState.PATROL -> {
                facingRight = dirToPlayer > 0f
                val patrolSpeed = 2.9f * speedMult
                bvx = dirToPlayer * patrolSpeed
                if (cooldown <= 0f) {
                    val roll = Random.nextFloat()
                    when {
                        roll < 0.36f -> {
                            // Corak 1: Lompat Hentak ke arah Mario
                            action = BossActionState.JUMPING
                            bvy = if (boss.enraged) -14.4f else -12.8f
                            bvx = dirToPlayer * (5.2f * speedMult)
                            cooldown = if (boss.enraged) 1.15f else 1.65f
                        }
                        roll < 0.74f -> {
                            // Corak 2: Tembak Bebola Plasma / Api (1-3 peluru)
                            action = BossActionState.SHOOTING
                            actionTimer = 0.40f
                            bvx = 0f
                            val volleyCount = when {
                                def.isBigBoss && boss.enraged -> 3
                                def.isBigBoss || boss.enraged -> 2
                                else -> 1
                            }
                            val projSpeed = (7.2f * speedMult).coerceAtMost(11.5f)
                            val fireX = if (facingRight) bx + boss.width + 0.1f else bx - 0.3f
                            val fireY = by + boss.height * 0.44f
                            for (k in 0 until volleyCount) {
                                val spreadVy = when (volleyCount) {
                                    1 -> -0.6f
                                    2 -> if (k == 0) -0.4f else -4.6f
                                    else -> when (k) {
                                        0 -> -0.2f
                                        1 -> -3.8f
                                        else -> -6.8f
                                    }
                                }
                                nextProjectiles.add(
                                    MarioBossProjectile(
                                        id = nextId(),
                                        x = fireX,
                                        y = fireY,
                                        vx = dirToPlayer * (projSpeed + k * 0.6f),
                                        vy = spreadVy,
                                        radius = if (def.isBigBoss) 0.32f else 0.27f,
                                        colorArgb = if (boss.enraged) 0xFFFF1744 else def.accentColorArgb,
                                        life = 4.2f,
                                        bounces = k > 0
                                    )
                                )
                            }
                            cooldown = if (boss.enraged) 1.25f else 1.80f
                        }
                        else -> {
                            // Corak 3: Isyarat Amaran -> Serbuan Pecut
                            action = BossActionState.WINDUP_CHARGE
                            actionTimer = if (boss.enraged) 0.42f else 0.58f
                            bvx = 0f
                            facingRight = dirToPlayer > 0f
                        }
                    }
                }
            }

            BossActionState.WINDUP_CHARGE -> {
                bvx = 0f
                if (Random.nextFloat() < 0.4f) {
                    particles.add(
                        MarioParticle(
                            x = bx + boss.width * 0.5f,
                            y = by + boss.height - 0.1f,
                            vx = Random.nextFloat() * 3f - 1.5f,
                            vy = -2.0f,
                            colorArgb = 0xFFFFD54F,
                            size = 0.16f,
                            life = 0.28f,
                            maxLife = 0.28f
                        )
                    )
                }
                if (actionTimer <= 0f) {
                    action = BossActionState.CHARGING
                    actionTimer = if (boss.enraged) 0.95f else 0.85f
                    bvx = (if (facingRight) 1f else -1f) * (8.4f * speedMult)
                }
            }

            BossActionState.CHARGING -> {
                if (Random.nextFloat() < 0.5f) {
                    particles.add(
                        MarioParticle(
                            x = bx + boss.width * 0.5f,
                            y = by + boss.height - 0.08f,
                            vx = -bvx * 0.25f,
                            vy = -1.6f,
                            colorArgb = 0xFFE0E0E0,
                            size = 0.17f,
                            life = 0.25f,
                            maxLife = 0.25f
                        )
                    )
                }
                if (actionTimer <= 0f) {
                    action = BossActionState.PATROL
                    cooldown = if (boss.enraged) 1.05f else 1.55f
                }
            }

            BossActionState.SHOOTING -> {
                bvx = 0f
                if (actionTimer <= 0f) {
                    action = BossActionState.PATROL
                }
            }

            BossActionState.JUMPING -> {
                // Pergerakan di udara dikawal fizik di bawah
            }

            BossActionState.DEFEATED -> Unit
        }

        // 5. Fizik Pergerakan Bos dalam Batas Arena
        bvy = (bvy + BOSS_GRAVITY * dt).coerceAtMost(BOSS_MAX_FALL)
        bx += bvx * dt
        by += bvy * dt

        if (bx < minX) {
            bx = minX
            if (action == BossActionState.CHARGING) {
                action = BossActionState.PATROL
                cooldown = if (boss.enraged) 1.0f else 1.45f
            }
            bvx = abs(bvx)
            facingRight = true
        } else if (bx > maxX) {
            bx = maxX
            if (action == BossActionState.CHARGING) {
                action = BossActionState.PATROL
                cooldown = if (boss.enraged) 1.0f else 1.45f
            }
            bvx = -abs(bvx)
            facingRight = false
        }

        if (by >= floorY) {
            val landedFromJump = action == BossActionState.JUMPING && bvy > 4f
            by = floorY
            bvy = 0f
            if (landedFromJump) {
                action = BossActionState.PATROL
                // Percikan habuk hentakan mendarat
                repeat(6) { k ->
                    particles.add(
                        MarioParticle(
                            x = bx + boss.width * 0.5f,
                            y = floorY + boss.height - 0.08f,
                            vx = (if (k % 2 == 0) 1f else -1f) * (2.5f + k * 0.6f),
                            vy = -2.2f - Random.nextFloat() * 1.5f,
                            colorArgb = 0xFFE0E0E0,
                            size = 0.18f,
                            life = 0.35f,
                            maxLife = 0.35f
                        )
                    )
                }
            }
        }

        boss = boss.copy(
            x = bx,
            y = by,
            vx = bvx,
            vy = bvy,
            facingRight = facingRight,
            action = action,
            actionTimer = actionTimer,
            attackCooldown = cooldown,
            hurtInvulnTimer = nextInvuln,
            animPhase = boss.animPhase + dt * (7.5f * speedMult)
        )

        // 6. Perlanggaran Mario vs Bos (Pijak Kepala = 2 HP, Sentuh Badan = Cedera Mario)
        if (!p.isDead) {
            val overlapBoss = p.x + p.width > boss.x + 0.14f && p.x < boss.x + boss.width - 0.14f &&
                p.y + p.height > boss.y + 0.10f && p.y < boss.y + boss.height - 0.06f
            if (overlapBoss) {
                val stomping = p.vy > 0.4f && (p.y + p.height - boss.y) < (boss.height * 0.45f)
                if (stomping) {
                    val pushDir = if (p.x + p.width * 0.5f < boss.x + boss.width * 0.5f) -1f else 1f
                    p = p.copy(vy = -11.6f, vx = pushDir * 4.4f)
                    playStomp = true

                    if (boss.hurtInvulnTimer <= 0f) {
                        val hit = applyDamage(
                            boss = boss,
                            damage = 2,
                            invulnDuration = 0.85f,
                            popupColor = 0xFF69F0AE,
                            particles = particles
                        )
                        boss = hit.boss
                        scoreDelta += hit.scoreDelta
                        if (hit.defeatedNow) {
                            playDefeat = true
                            banner = hit.banner
                            bannerTimer = 2.4f
                        } else if (hit.enteredPhase2) {
                            playRoar = true
                            banner = hit.banner
                            bannerTimer = 1.9f
                        } else {
                            playHit = true
                        }
                    }
                } else if (p.invulnTimer <= 0f && !devGodMode) {
                    val hurtOutcome = hurtMario(p)
                    p = hurtOutcome.first
                    playHurt = true
                    marioDied = hurtOutcome.second
                }
            }
        }

        // 7. Kemas Kini Peluru Bos & Perlanggaran dengan Mario
        val survivingProjs = mutableListOf<MarioBossProjectile>()
        if (!boss.isDefeated) {
            for (proj in nextProjectiles) {
                val nLife = proj.life - dt
                if (nLife <= 0f) continue

                var pvy = proj.vy
                if (proj.bounces) {
                    pvy = (pvy + 22.0f * dt).coerceAtMost(12.0f)
                }
                val px = proj.x + proj.vx * dt
                var py = proj.y + pvy * dt

                if (px < def.arenaStartCol - 1.5f || px > def.arenaEndCol + 1.5f || py > MarioLevels.ROWS + 1f) {
                    continue
                }

                // Lantun di lantai arena untuk peluru melantun
                val floorLimit = (MarioLevels.ROWS - 2).toFloat() - proj.radius
                if (proj.bounces && py >= floorLimit) {
                    py = floorLimit
                    pvy = -8.4f
                }

                // Henti jika melanggar blok pejal (pelantar tengah/tepi)
                val hitCol = floor(px).toInt()
                val hitRow = floor(py).toInt()
                val hitWall = !proj.bounces &&
                    hitRow in tiles.indices &&
                    hitCol in tiles[hitRow].indices &&
                    tiles[hitRow][hitCol] != TileType.EMPTY
                if (hitWall) {
                    spawnSparks(px, py, proj.colorArgb, 4, particles)
                    continue
                }

                // Semak kena Mario
                if (!p.isDead &&
                    px + proj.radius > p.x + 0.08f && px - proj.radius < p.x + p.width - 0.08f &&
                    py + proj.radius > p.y + 0.08f && py - proj.radius < p.y + p.height - 0.08f
                ) {
                    spawnSparks(px, py, proj.colorArgb, 6, particles)
                    if (p.invulnTimer <= 0f && !devGodMode) {
                        val hurtOutcome = hurtMario(p)
                        p = hurtOutcome.first
                        playHurt = true
                        marioDied = hurtOutcome.second
                    }
                    continue
                }

                survivingProjs.add(proj.copy(x = px, y = py, vy = pvy, life = nLife))
            }
        }

        return BossStepResult(
            boss = boss,
            projectiles = survivingProjs,
            player = p,
            scoreDelta = scoreDelta,
            banner = banner,
            bannerTimer = bannerTimer,
            playBossRoar = playRoar,
            playBossHit = playHit,
            playBossDefeat = playDefeat,
            playMarioStomp = playStomp,
            playMarioHurt = playHurt,
            marioDied = marioDied
        )
    }

    private fun hurtMario(p: MarioPlayerState): Pair<MarioPlayerState, Boolean> {
        return if (p.power != MarioPower.SMALL) {
            val oldH = p.height
            val newH = 0.92f
            p.copy(
                power = MarioPower.SMALL,
                y = p.y + (oldH - newH),
                invulnTimer = 2.0f,
                vy = -5.8f
            ) to false
        } else {
            p.copy(
                isDead = true,
                vy = -12.0f,
                vx = 0f,
                deadTimer = 0f
            ) to true
        }
    }

    private fun spawnSparks(
        x: Float,
        y: Float,
        colorArgb: Long,
        count: Int,
        out: MutableList<MarioParticle>
    ) {
        repeat(count) { i ->
            out.add(
                MarioParticle(
                    x = x,
                    y = y,
                    vx = Random.nextFloat() * 8.4f - 4.2f,
                    vy = Random.nextFloat() * 7.5f - 5.2f,
                    colorArgb = if (i % 3 == 0) 0xFFFFFFFF else colorArgb,
                    size = 0.18f,
                    life = 0.45f,
                    maxLife = 0.45f
                )
            )
        }
    }
}
