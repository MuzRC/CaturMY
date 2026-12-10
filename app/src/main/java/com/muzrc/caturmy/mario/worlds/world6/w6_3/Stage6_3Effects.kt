package com.muzrc.caturmy.mario.worlds.world6.w6_3

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal object Stage6_3Effects {

    val brickShardColor: Long = 0xFFFFB74D

    fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        // Jalur angin senja & daun emas meluncur ke kanan ikut angin belakang +4.5
        if (Random.nextFloat() < 0.26f) {
            val isStreak = Random.nextBoolean()
            out.add(
                MarioParticle(
                    x = cameraX - 0.5f,
                    y = 1.4f + Random.nextFloat() * 9.5f,
                    vx = 9.5f + Random.nextFloat() * 3.8f,
                    vy = if (isStreak) 0f else (0.5f - Random.nextFloat() * 1.0f),
                    colorArgb = if (isStreak) 0x99FFF8E1 else 0xDDFFAB40,
                    size = if (isStreak) 0.14f else 0.12f,
                    life = 0.90f,
                    maxLife = 0.90f,
                    noGravity = true
                )
            )
        }
    }
}
