package com.example.rainsimulator.Simulator

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.rainsimulator.Simulator.Background.Background
import com.example.rainsimulator.Simulator.Rain.RainSim
import com.example.rainsimulator.Simulator.Rain.SoundController
import com.example.rainsimulator.Simulator.Water.WaterSim

object Simulator {

    fun startSim() {
        WaterSim.init();
        RainSim.initRain();
    }

    fun update(deltaTime: Float, soundController: SoundController) {
        soundController.updateAmbient(
            activeDropCount = Globals.DROP_COUNT,
            windSpeedMps = Globals.WIND_SPEED
        )
        RainSim.update(deltaTime, soundController);
        WaterSim.update(deltaTime);
        Background.update(deltaTime);
    }

    fun touchDown(position: Offset) {

    }
    fun touchUp(position: Offset) {
        // WaterSim.splash(position.x.toInt(), position.y.toInt(), 200);
    }
    fun touchMove(position: Offset) {

    }

    fun onDraw(scope: DrawScope) {
        Background.onDraw(scope);
        WaterSim.onDraw(scope);
        RainSim.onDraw(scope);
    }
}