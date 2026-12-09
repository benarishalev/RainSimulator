package com.example.rainsimulator.Simulator.Rain

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.rainsimulator.ScreenInfo
import com.example.rainsimulator.Simulator.Globals
import kotlin.random.Random

object RainSim {
    var drops: Array<Rain>? = null;

    var rnd = Random(42);

    fun initRain() {
        drops = Array(Globals.DROP_COUNT) {
            getRain(true);
        }
    }

    fun update(deltaTime: Float, soundController: SoundController) {
        this.simulate(deltaTime, soundController);
    }

    fun getRain(randomY: Boolean) : Rain {
        return Rain(
            (rnd.nextFloat()*2f - 1f) * ScreenInfo.width,
            (if (randomY) rnd.nextFloat()*(ScreenInfo.height-Globals.WATER_SIZE) else 0f),
            rnd.nextFloat(),
            Globals.CLOUD_HEIGHT,
            0.0001f
        );
    }

    fun simulate(deltaTime: Float, soundController: SoundController) {
        if (this.drops == null) return;
        for (i in 0 until Globals.DROP_COUNT) {
            if (this.drops!![i].simulate(deltaTime)) {
                this.drops!![i] = getRain(false);
            }
        }
    }


    fun onDraw(scope: DrawScope) {
        if (this.drops == null) return;
        for (drop in this.drops!!) {
            drop.onDraw(scope);
        }
    }
}