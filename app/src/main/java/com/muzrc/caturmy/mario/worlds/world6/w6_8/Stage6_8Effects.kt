package com.muzrc.caturmy.mario.worlds.world6.w6_8

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal object Stage6_8Effects {

    val brickShardColor: Long = 0xFFFF6D00
    val skidDustColor: Long = 0xFFFFCC80

    fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        // Jalur percikan bara panas meluncur pantas ke kanan ikut gelombang bahang +5.2
        if (Random.nextFloat() < 0.30f) {
            out.add(
                MarioParticle(
                    x = cameraX - 0.5f,
                    y = 1.4f + Random.nextFloat() * 10.2f,
                    vx = 11.5f + Random.nextFloat() * 3.8f,
                    vy = -0.9f + Random.nextFloat() * 1.4f,
                    colorArgb = if (Random.nextBoolean()) 0xEEFFD54F else 0xEEFF3D00,
                    size = 0.14f,
                    life = 0.80f,
                    maxLife = 0.80f,
                    noGravity = true
                )
            )
        }
    }
}
