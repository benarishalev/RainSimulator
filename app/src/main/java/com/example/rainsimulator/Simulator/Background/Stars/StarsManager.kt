package com.example.rainsimulator.Simulator.Background.Stars

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.rainsimulator.ScreenInfo
import com.example.rainsimulator.Simulator.Background.Background
import com.example.rainsimulator.Simulator.Globals

object StarsManager {
    lateinit var stars: Array<Star>;

    init {
        this.initStars();
    }

    fun initStars() {
        this.stars = Array(Globals.STAR_COUNT) {
            getStar(true);
        }
    }

    fun getStar(randomX: Boolean) : Star {
        return Star(
            if (randomX) Background.rnd.nextFloat() * ScreenInfo.width else 0f,
            Background.rnd.nextFloat() * ScreenInfo.height,
            Background.rnd.nextFloat()
        )
    }

    fun update(deltaTime: Float) {
        for (i in 0 until Globals.STAR_COUNT) {
            if (this.stars[i].update(deltaTime)) {
                this.stars[i] = getStar(false);
            }
        }
    }

    fun onDraw(scope: DrawScope) {
        for (star in this.stars) {
            star.onDraw(scope);
        }
    }
}