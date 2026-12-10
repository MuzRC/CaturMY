package com.muzrc.caturmy.mario.worlds.world6.w6_7

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal object Stage6_7Effects {

    val brickShardColor: Long = 0xFF76FF03
    val skidDustColor: Long = 0xFFB9F6CA

    fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        // Wap eliksir hijau & percikan kristal ungu naik dari kawah alkimia
        if (Random.nextFloat() < 0.25f) {
            out.add(
                MarioParticle(
                    x = cameraX + Random.nextFloat() * 18f,
                    y = 12.4f,
                    vx = Random.nextFloat() * 1.2f - 0.6f,
                    vy = -2.1f - Random.nextFloat() * 1.3f,
                    colorArgb = if (Random.nextBoolean()) 0xDD76FF03 else 0xDDE040FB,
                    size = 0.14f,
                    life = 1.25f,
                    maxLife = 1.25f,
                    noGravity = true
                )
            )
        }
    }
}
