package com.example.rainsimulator.Simulator.Background.Lightning

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.rainsimulator.ScreenInfo
import com.example.rainsimulator.Simulator.Background.Background
import com.example.rainsimulator.Simulator.Globals

object LightningManager {
    var lightnings = mutableListOf<Lightning>();

    fun update(deltaTime: Float) {
        if (Background.rnd.nextFloat() > Globals.LIGHTNING_CHANCE / 100f) {
            lightnings.add(
                Lightning(
                    Point(Background.rnd.nextFloat() * ScreenInfo.width, 100f),
                    Point(Background.rnd.nextFloat() * ScreenInfo.width, (ScreenInfo.height - Globals.WATER_SIZE).toFloat()),
                    Globals.LIGHTNING_DENSITY
                )
            )
        }


        var toRemove = mutableListOf<Lightning>();
        for (lightning in lightnings) {
            if (lightning.update(deltaTime)) {
                toRemove.add(lightning);
            }
        }

        for (lightning in toRemove) {
            lightnings.remove(lightning);
        }
    }

    fun onDraw(scope: DrawScope) {
        for (lightning in lightnings) {
            lightning.onDraw(scope);
        }
    }
}