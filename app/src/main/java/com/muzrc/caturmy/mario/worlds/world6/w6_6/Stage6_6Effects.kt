package com.muzrc.caturmy.mario.worlds.world6.w6_6

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal object Stage6_6Effects {

    val brickShardColor: Long = 0xFFFF80AB
    val skidDustColor: Long = 0xFFE0F7FA

    fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        // Buih cahaya langit ditiup ke kiri ikut angin lawan -3.5
        if (Random.nextFloat() < 0.24f) {
            val col = when (Random.nextInt(3)) {
                0 -> 0xDDFF80AB
                1 -> 0xDD64FFDA
                else -> 0xDD80D8FF
            }
            out.add(
                MarioParticle(
                    x = cameraX + 18.2f,
                    y = 1.5f + Random.nextFloat() * 10.0f,
                    vx = -5.5f - Random.nextFloat() * 2.2f,
                    vy = -0.7f - Random.nextFloat() * 0.8f,
                    colorArgb = col,
                    size = 0.15f,
                    life = 1.2f,
                    maxLife = 1.2f,
                    noGravity = true
                )
            )
        }
    }
}
