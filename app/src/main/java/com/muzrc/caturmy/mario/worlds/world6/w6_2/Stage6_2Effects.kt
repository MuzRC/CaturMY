package com.muzrc.caturmy.mario.worlds.world6.w6_2

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal object Stage6_2Effects {

    val brickShardColor: Long = 0xFF7E57C2
    val skidDustColor: Long = 0xFFF3E5F5

    fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        // Serpihan cahaya prisma kaca patri melayang perlahan
        if (Random.nextFloat() < 0.20f) {
            val col = when (Random.nextInt(4)) {
                0 -> 0xDDFF4081
                1 -> 0xDD40C4FF
                2 -> 0xDDFFD54F
                else -> 0xDD69F0AE
            }
            out.add(
                MarioParticle(
                    x = cameraX + Random.nextFloat() * 18f,
                    y = 1.2f + Random.nextFloat() * 9.5f,
                    vx = Random.nextFloat() * 0.8f - 0.4f,
                    vy = 0.5f + Random.nextFloat() * 0.6f,
                    colorArgb = col,
                    size = 0.14f,
                    life = 1.3f,
                    maxLife = 1.3f,
                    noGravity = true
                )
            )
        }
    }
}
