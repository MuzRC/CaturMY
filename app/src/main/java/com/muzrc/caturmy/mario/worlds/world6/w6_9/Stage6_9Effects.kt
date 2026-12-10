package com.muzrc.caturmy.mario.worlds.world6.w6_9

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal object Stage6_9Effects {

    val brickShardColor: Long = 0xFFFFD54F
    val skidDustColor: Long = 0xFFFFF8E1

    fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        // Percikan cahaya cakerawala emas & putih meluncur ke kiri ikut angin lawan -4.5
        if (Random.nextFloat() < 0.30f) {
            val col = when (Random.nextInt(3)) {
                0 -> 0xEEFFD54F
                1 -> 0xEEFFFFFF
                else -> 0xDDFFE082
            }
            out.add(
                MarioParticle(
                    x = cameraX + 18.2f,
                    y = 1.0f + Random.nextFloat() * 10.6f,
                    vx = -8.2f - Random.nextFloat() * 3.0f,
                    vy = -1.0f + Random.nextFloat() * 2.0f,
                    colorArgb = col,
                    size = 0.14f,
                    life = 0.95f,
                    maxLife = 0.95f,
                    noGravity = true
                )
            )
        }
    }
}
