package com.example.rainsimulator.Simulator.Rain

import android.provider.Settings
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.rainsimulator.ScreenInfo
import com.example.rainsimulator.Simulator.Globals
import com.example.rainsimulator.Simulator.Water.WaterSim
import java.security.GuardedObject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

class Rain(var x: Float, var y: Float, var z: Float, // 0-1
           cloudHeight: Float, var dropSize: Float // m^2
) {
    var velocityX = 0f; // m\s
    var velocityY = 0f; // m\s

    var nextX = 0f;
    var nextY = 0f;

    var hitSpot: Int = 0;
    var vTerminal = 0f;

    init {
        // set the init velocity of the drop from the top of the screen!
        hitSpot = (ScreenInfo.height - (Globals.WATER_SIZE-(Globals.WATER_SIZE.toFloat() * z))).toInt();

        val numerator = 2f * Globals.DROP_MASS * Globals.GRAVITY;
        val denominator = Globals.AIR_DENSITY * Globals.DRAG * this.dropSize;
        vTerminal = sqrt(numerator / denominator);

        val vt2 = vTerminal * vTerminal;
        val exponent = (-2f * Globals.GRAVITY * cloudHeight) / vt2;
        val v2 = vt2 - vt2 * exp(exponent);
        this.velocityY = sqrt(maxOf(0f, v2));


        val radians = Globals.WIND_DIRECTION * PI.toFloat() / 180f;
        this.velocityX = Globals.WIND_SPEED * sin(radians);
    }

    fun simulate(deltaTime: Float) : Boolean {
        this.x += this.velocityX * deltaTime * Globals.PIXELS_PER_METER;
        this.y += this.velocityY * deltaTime * Globals.PIXELS_PER_METER;

        this.nextX = this.x + this.velocityX * 0.02f * Globals.PIXELS_PER_METER;
        this.nextY = this.y + this.velocityY * 0.02f * Globals.PIXELS_PER_METER;

        // y acceleration
        val a = Globals.GRAVITY * (1f - (this.velocityY*this.velocityY) / (this.vTerminal*this.vTerminal));
        this.velocityY += a * deltaTime;

        if (this.y >= hitSpot) {
            val waterSpot = z * ScreenInfo.height.toFloat();
            WaterSim.splash(this.x.toInt(), waterSpot.toInt(), (this.velocityY).toInt());
            return true;
        }
        return false;
    }

    fun onDraw(scope: DrawScope) {
        with (scope) {
            drawLine(
                color = Color(200, 200, 255, (z.coerceIn(0.1f, 0.4f)*255f).toInt()),
                start = Offset(x, y),
                end = Offset(nextX, nextY),
                strokeWidth = 5f * z.coerceIn(0.5f, 1f)
            )
        }
    }
}