package com.example.rainsimulator.Simulator.Water

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.rainsimulator.ScreenInfo
import com.example.rainsimulator.Simulator.Globals
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

object WaterSim {
    var grid: IntArray = IntArray(0);
    var prev: IntArray = IntArray(0);
    var coloredGrid = IntArray(0);

    var bitmap: Bitmap? = null;
    var imageBitmap: ImageBitmap? = null;

    var width: Int = 0;
    var height: Int = 0;

    const val resolution: Int = 6;
    const val splashSize: Int = 20;

    private val colorLut = IntArray(256);

    private var tick: Int = 0;
    private var waveTime = 0f;

    private val rnd = Random(42);

    fun initColorLut() {
        val calm = 0xFF0E4A66.toInt();
        val shadow = 0xFF0A364D.toInt();
        val highlight = 0xFFCFFAFE.toInt();

        for (idx in 0..255) {
            val v = (idx - 128) / 128f;
            colorLut[idx] = if (v < 0f) {
                lerpColor(calm, shadow, -v);
            } else {
                lerpColor(calm, highlight, v);
            }
        }
    }

    fun init() {
        width = ScreenInfo.width / resolution;
        height = ScreenInfo.height / resolution;

        grid = IntArray(width*height);
        prev = IntArray(width*height);
        coloredGrid = IntArray(width*height);

        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap = bmp;
        imageBitmap = bmp.asImageBitmap();

        initColorLut()
    }

    fun splash(x: Int, y: Int, strength: Int) {
        val radiusSq = splashSize * splashSize
        val maxX = width - 1
        val maxY = height - 1

        for (offY in -splashSize..splashSize) {
            val py = y + offY
            for (offX in -splashSize..splashSize) {
                if (offX * offX + offY * offY <= radiusSq) {
                    val px = x + offX
                    val newX = (px / resolution).coerceIn(0, maxX)
                    val newY = (py / resolution).coerceIn(0, maxY)
                    grid[newX + newY * width] += (strength - grid[newX + newY * width]) / 3;
                }
            }
        }
    }

    fun update(deltaTime: Float) {
        simulate(deltaTime);
    }

    fun simulate(deltaTime: Float) {
        waveTime = (waveTime + (Globals.WIND_SPEED * deltaTime)) % (PI.toFloat() * 200f);

        val prev = this.prev;
        val curr = this.grid;

        for (y in 1 until height-1) {
            for (x in 1 until width-1) {
                val left = prev[x-1 + y * width];
                val right = prev[x+1 + y * width];
                val up = prev[x + (y+1) * width];
                val down = prev[x + (y-1) * width];

                val neighborSum = left + right + up + down
                var newHeight = ((neighborSum) shr 1) - curr[x + y * width];
                newHeight -= (newHeight shr 5);

                curr[x + y * width] = newHeight;
            }
        }

        this.prev = curr;
        this.grid = prev;
    }

    private fun lerpColor(c0: Int, c1: Int, t: Float): Int {
        val k = t.coerceIn(0f, 1f)
        val a0 = (c0 ushr 24) and 0xFF
        val r0 = (c0 ushr 16) and 0xFF
        val g0 = (c0 ushr 8) and 0xFF
        val b0 = c0 and 0xFF

        val a1 = (c1 ushr 24) and 0xFF
        val r1 = (c1 ushr 16) and 0xFF
        val g1 = (c1 ushr 8) and 0xFF
        val b1 = c1 and 0xFF

        val a = (a0 + ((a1 - a0) * k)).toInt()
        val r = (r0 + ((r1 - r0) * k)).toInt()
        val g = (g0 + ((g1 - g0) * k)).toInt()
        val b = (b0 + ((b1 - b0) * k)).toInt()

        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun onDraw(scope: DrawScope) {
        val bmp = bitmap ?: return;
        val imgBmp = imageBitmap ?: return;
        val data = grid;
        val pixels = coloredGrid;

        val amplitude = 16f;
        val angleRad = Globals.WIND_DIRECTION.toDouble() * PI.toFloat() / 180f;
        val frequencyX = 0.16f * sin(angleRad);
        val frequencyY = -0.02f * cos(angleRad);

        for (y in 0 until height) {
            val rowOffset = y * width;
            val yTerm = y * frequencyY;
            for (x in 0 until width) {
                val i = x + rowOffset;

                val wave1 = sin(x * frequencyX + yTerm - waveTime);
                val wave2 = sin(x * 0.05f - yTerm * 1.5f - waveTime * 0.7f) * 0.5f;
                val ambientRipple = ((wave1 + wave2) * amplitude).toInt();

                var clamped = (data[i] + ambientRipple).coerceIn(-200, 200);
                val lutIdx = ((clamped + 200) * 255) / 400;

                val baseColor = colorLut[lutIdx];

                val alpha = (y.toFloat()/height) * 255f;

                pixels[i] = (baseColor and 0x00FFFFFF) or (alpha.toInt() shl 24);
            }
        }
        bmp.setPixels(pixels, 0, width, 0, 0, width, height);

        with (scope) {
            drawRect(
                color = Color.Black,
                topLeft = Offset(0f, (ScreenInfo.height - Globals.WATER_SIZE).toFloat()),
                size = Size(ScreenInfo.width.toFloat(), Globals.WATER_SIZE.toFloat())
            )
            drawImage(
                image = imgBmp,
                dstOffset = IntOffset(x = 0, y = ScreenInfo.height - Globals.WATER_SIZE),
                dstSize = IntSize(ScreenInfo.width, Globals.WATER_SIZE),
                filterQuality = FilterQuality.None
            )
        }
    }
}