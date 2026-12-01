package com.example.memquiz.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Wykrywa ruchy telefonu na podstawie akcelerometru (wymaganie a).
 *
 * - Potrząśnięcie: chwilowe przyspieszenie > SHAKE_THRESHOLD_G razy g.
 * - Przechylenie w lewo/prawo: składowa grawitacji na osi X
 *   (po wygładzeniu filtrem dolnoprzepustowym) przekracza TILT_THRESHOLD.
 *   Kolejne przechylenie zadziała dopiero po powrocie telefonu do pionu.
 */
class MotionDetector(
    private val onShake: () -> Unit,
    private val onTiltLeft: () -> Unit,
    private val onTiltRight: () -> Unit
) : SensorEventListener {

    private val gravity = FloatArray(3)
    private var lastShakeTime = 0L
    private var tiltArmed = false // true = telefon był w pionie, można wykryć przechylenie

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val now = SystemClock.elapsedRealtime()

        // 1) Potrząśnięcie – liczone na surowych wartościach
        val gForce = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
        if (gForce > SHAKE_THRESHOLD_G && now - lastShakeTime > SHAKE_COOLDOWN_MS) {
            lastShakeTime = now
            tiltArmed = false // potrząśnięcie nie może zostać uznane za przechylenie
            onShake()
            return
        }
        if (now - lastShakeTime < SHAKE_COOLDOWN_MS) return

        // 2) Przechylenie – na wygładzonej grawitacji (filtr dolnoprzepustowy)
        for (i in 0..2) {
            gravity[i] = ALPHA * gravity[i] + (1 - ALPHA) * event.values[i]
        }
        val gx = gravity[0]

        if (abs(gx) < NEUTRAL_THRESHOLD) {
            tiltArmed = true
        } else if (tiltArmed) {
            // Prawa krawędź w dół -> X ujemne; lewa krawędź w dół -> X dodatnie
            if (gx < -TILT_THRESHOLD) {
                tiltArmed = false
                onTiltRight()
            } else if (gx > TILT_THRESHOLD) {
                tiltArmed = false
                onTiltLeft()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val SHAKE_THRESHOLD_G = 2.5f
        private const val SHAKE_COOLDOWN_MS = 1000L
        private const val TILT_THRESHOLD = 5.0f    // m/s², ok. 30° przechylenia
        private const val NEUTRAL_THRESHOLD = 2.0f // m/s², ok. 12° – "telefon prosto"
        private const val ALPHA = 0.8f
    }
}

/**
 * Rejestruje akcelerometr, gdy ekran jest widoczny, i wyrejestrowuje go po wyjściu.
 */
@Composable
fun MotionSensorEffect(
    onShake: () -> Unit,
    onTiltLeft: () -> Unit,
    onTiltRight: () -> Unit
) {
    val context = LocalContext.current
    // Zawsze wywołujemy najnowsze wersje lambd (zmieniają się z każdym pytaniem)
    val currentOnShake by rememberUpdatedState(onShake)
    val currentOnTiltLeft by rememberUpdatedState(onTiltLeft)
    val currentOnTiltRight by rememberUpdatedState(onTiltRight)

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val detector = MotionDetector(
            onShake = { currentOnShake() },
            onTiltLeft = { currentOnTiltLeft() },
            onTiltRight = { currentOnTiltRight() }
        )
        if (accelerometer != null) {
            sensorManager.registerListener(detector, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }
        onDispose {
            sensorManager.unregisterListener(detector)
        }
    }
}
