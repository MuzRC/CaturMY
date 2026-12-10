package com.muzrc.caturmy.mario.worlds.world6.w6_4

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal object Stage6_4Effects {

    val brickShardColor: Long = 0xFFFFB300
    val skidDustColor: Long = 0xFFFFE082

    fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        // Debunga emas terapung & titisan madu berkilau
        if (Random.nextFloat() < 0.22f) {
            val isDrop = Random.nextFloat() < 0.35f
            out.add(
                MarioParticle(
                    x = cameraX + Random.nextFloat() * 18f,
                    y = if (isDrop) 0.5f else (2.0f + Random.nextFloat() * 9.0f),
                    vx = if (isDrop) 0f else (Random.nextFloat() * 1.0f - 0.5f),
                    vy = if (isDrop) (2.4f + Random.nextFloat() * 1.2f) else (-0.5f - Random.nextFloat() * 0.5f),
                    colorArgb = if (isDrop) 0xEEFFB300 else 0xDDFFF176,
                    size = if (isDrop) 0.14f else 0.12f,
                    life = 1.35f,
                    maxLife = 1.35f,
                    noGravity = true
                )
            )
        }
    }
}
