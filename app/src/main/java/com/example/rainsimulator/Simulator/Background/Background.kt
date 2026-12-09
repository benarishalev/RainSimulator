package com.example.rainsimulator.Simulator.Background

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.rainsimulator.Simulator.Background.Lightning.LightningManager
import com.example.rainsimulator.Simulator.Background.Stars.StarsManager
import kotlin.random.Random

object Background {
    val rnd = Random(42);

    fun update(deltaTime: Float) {
        StarsManager.update(deltaTime);
        LightningManager.update(deltaTime);
    }

    fun onDraw(scope: DrawScope) {
        StarsManager.onDraw(scope);
        LightningManager.onDraw(scope);
    }
}