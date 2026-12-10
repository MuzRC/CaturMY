package com.muzrc.caturmy.mario.worlds.world6.w6_5

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal object Stage6_5Effects {

    val brickShardColor: Long = 0xFF00ACC1
    val skidDustColor: Long = 0xFFB2EBF2

    fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        // Buih tekanan air & gegelang sonar hijau naik perlahan
        if (Random.nextFloat() < 0.22f) {
            val isSonar = Random.nextFloat() < 0.30f
            out.add(
                MarioParticle(
                    x = cameraX + Random.nextFloat() * 18f,
                    y = 12.2f,
                    vx = Random.nextFloat() * 0.7f - 0.35f,
                    vy = -2.0f - Random.nextFloat() * 1.1f,
                    colorArgb = if (isSonar) 0xCC69F0AE else 0xBB80DEEA,
                    size = if (isSonar) 0.17f else 0.14f,
                    life = 1.5f,
                    maxLife = 1.5f,
                    noGravity = true
                )
            )
        }
    }
}
