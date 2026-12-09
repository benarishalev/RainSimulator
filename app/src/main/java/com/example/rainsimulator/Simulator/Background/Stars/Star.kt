package com.example.rainsimulator.Simulator.Background.Stars

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.rainsimulator.ScreenInfo
import com.example.rainsimulator.Simulator.Globals

class Star(var x: Float, var y: Float, var z: Float) {
    fun update(deltaTime: Float) : Boolean {
        x += Globals.STAR_VELOCITY * deltaTime * Globals.PIXELS_PER_METER;

        if (x > ScreenInfo.width) {
            return true;
        }
        return false;
    }
    fun onDraw(scope: DrawScope) {
        with (scope) {
            val color = Color((z*255f).toInt(), (z*255f).toInt(), (z*255f).toInt());
            val radius = z.coerceIn(0.5f, 1f) * 7f
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to color,
                    0.35f to color.copy(alpha = 0.5f),
                    1.0f to Color.Transparent,
                    center = Offset(x, y),
                    radius = radius
                ),
                center = Offset(x, y),
                radius = radius
            )
        }
    }
}