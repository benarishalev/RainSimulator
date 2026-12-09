package com.example.rainsimulator.Simulator.Background.Lightning

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.rainsimulator.Simulator.Background.Background
import com.example.rainsimulator.Simulator.Globals
import kotlin.collections.mutableListOf

class Point(var x: Float, var y: Float);

class Lightning(start: Point, end: Point, var resolution: Int) {
    var points: List<Point>;

    var countDrawing = 0;
    var timeCounting = 0f;
    var fading = 1f;

    init {
        points = this.create(start, end, resolution);
    }

    fun create(start: Point, end: Point, c: Int) : List<Point> {
        return listOf(start) + generate(start, end, c) + end;
    }

    fun generate(start: Point, end: Point, c: Int) : List<Point> {
        if (c == 0) {
            return mutableListOf();
        }

        val mid = Point(
            (start.x + end.x) / 2f + (Background.rnd.nextFloat()*2f-1f) * 20f*c,
            (start.y + end.y) / 2f + (Background.rnd.nextFloat()*2f-1f) * 20f*c
        );

        val left = generate(start, mid, c-1);
        val right = generate(mid, end, c-1);

        return left + mutableListOf(mid) + right;
    }

    fun update(deltaTime: Float) : Boolean {
        timeCounting += deltaTime;
        if (timeCounting >= Globals.LIGHTNING_SPEED && countDrawing < this.points.size) {
            countDrawing += (timeCounting / Globals.LIGHTNING_SPEED).toInt();
            countDrawing = countDrawing.coerceIn(0, this.points.size);
            timeCounting = 0f;
        }
        if (countDrawing == this.points.size) {
            this.fading = 1f - (timeCounting / Globals.LIGHTNING_FADING_TIME).coerceIn(0f, 1f);
        }
        if (this.fading == 0f) {
            return true;
        }
        return false;
    }

    fun onDraw(scope: DrawScope) {
        with (scope) {
            for (i in 1 until countDrawing) {
                val alpha = 255 - ((i.toFloat() / countDrawing) * 255f).toInt();
                drawLine(
                    color = Color(255, 255, 255, (alpha * fading).toInt()),
                    start = Offset(points.get(i).x, points.get(i).y),
                    end = Offset(points.get(i-1).x, points.get(i-1).y),
                    strokeWidth = 10f
                )
            }
        }
    }
}