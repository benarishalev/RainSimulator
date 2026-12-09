package com.example.rainsimulator

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.window.layout.WindowMetricsCalculator
import com.example.rainsimulator.Simulator.Rain.SoundController
import com.example.rainsimulator.Simulator.Simulator
import com.example.rainsimulator.Simulator.Water.WaterSim

class MainActivity : ComponentActivity() {
    lateinit var soundController: SoundController;

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);

        enableEdgeToEdge();

        soundController = SoundController(this);

        val metrics = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(this);
        val bounds = metrics.bounds;

        setContent {
            ScreenInfo.update(
                width = bounds.width(),
                height = bounds.height()
            )

            Simulator.startSim();

            appManager(this);
        }
    }

    override fun onResume() {
        super.onResume()
        soundController.start()
    }

    override fun onPause() {
        soundController.pause()
        super.onPause()
    }

    override fun onDestroy() {
        soundController.release()
        super.onDestroy()
    }
}


@Composable
fun runSimulator(currentScreen: String, onNavigate: (String) -> Unit, context: Context) {
    var frameTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        var lastFrameNanos = withFrameNanos { it }

        while (true) {
            withFrameNanos { currentFrameNanos ->
                val dt = ((currentFrameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f);
                lastFrameNanos = currentFrameNanos;

                Simulator.update(dt, (context as MainActivity).soundController);

                frameTick++;
            }
        }
    }

    Canvas(modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown();
                down.consume();
                Simulator.touchDown(down.position);

                do {
                    val event = awaitPointerEvent();
                    event.changes.forEach { change ->
                        if (change.pressed) {
                            if (change.positionChange() != Offset.Zero) {
                                Simulator.touchMove(change.position);
                            }
                            change.consume();
                        } else {
                            Simulator.touchUp(change.position);
                            change.consume();
                        }
                    }
                } while (event.changes.any { it.pressed })
            }
        }
    ) {
        frameTick;

        Simulator.onDraw(this);
    }
}

@Composable
fun appManager(context: Context) {
    var currentScreen by remember { mutableStateOf("sim") };

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)

    ) {
        if (currentScreen == "sim") {
            runSimulator(
                currentScreen = currentScreen,
                onNavigate = { newScreen ->
                    currentScreen = newScreen;
                },
                context
            );
        }
    }
}