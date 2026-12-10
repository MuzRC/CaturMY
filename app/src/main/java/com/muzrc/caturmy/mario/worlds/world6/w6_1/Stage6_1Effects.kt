package com.muzrc.caturmy.mario.worlds.world6.w6_1

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal object Stage6_1Effects {

    val brickShardColor: Long = 0xFF4DB6AC

    fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        // Percikan kabus air terjun & daun zamrud melayang lembut
        if (Random.nextFloat() < 0.22f) {
            val isMist = Random.nextFloat() < 0.68f
            out.add(
                MarioParticle(
                    x = cameraX + Random.nextFloat() * 18f,
                    y = if (isMist) (9.5f + Random.nextFloat() * 2.8f) else 0.4f,
                    vx = if (isMist) (Random.nextFloat() * 1.2f - 0.6f) else (-1.4f - Random.nextFloat() * 0.9f),
                    vy = if (isMist) (-1.1f - Random.nextFloat() * 0.9f) else (1.2f + Random.nextFloat() * 0.7f),
                    colorArgb = if (isMist) 0xBBE0F7FA else 0xCC69F0AE,
                    size = if (isMist) 0.15f else 0.13f,
                    life = 1.35f,
                    maxLife = 1.35f,
                    noGravity = true
                )
            )
        }
    }
}
