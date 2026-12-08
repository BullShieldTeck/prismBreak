package com.example.audio

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs

/**
 * Low-latency tilt controller using device accelerometer/gravity sensor.
 * Requires zero Android manifest permissions.
 */
class TiltController(
    context: Context,
    private val onTiltVelocity: (normalizedX: Float) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val sensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
        ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var smoothedTilt = 0f
    private var registered = false

    val isAvailable: Boolean get() = sensor != null

    fun start() {
        val s = sensor ?: return
        if (!registered) {
            smoothedTilt = 0f
            sensorManager?.registerListener(this, s, SensorManager.SENSOR_DELAY_GAME)
            registered = true
        }
    }

    fun stop() {
        if (registered) {
            sensorManager?.unregisterListener(this)
            registered = false
            smoothedTilt = 0f
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val values = event?.values ?: return
        // On portrait Android devices, tilting left increases +X, tilting right decreases -X
        val rawX = -values[0]
        // Low-pass filter for smooth arcade feel without jitter
        smoothedTilt = smoothedTilt * 0.65f + rawX * 0.35f
        val deadzone = 0.42f
        val normalized = if (abs(smoothedTilt) < deadzone) {
            0f
        } else {
            val adjusted = if (smoothedTilt > 0f) smoothedTilt - deadzone else smoothedTilt + deadzone
            (adjusted / 4.2f).coerceIn(-1.4f, 1.4f)
        }
        onTiltVelocity(normalized)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
