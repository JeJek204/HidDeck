package com.hiddeck.app.hid

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.truncate

/**
 * Gyroscope-based Air Mouse controller (like LG Magic Remote).
 * Maps phone yaw (Z) -> cursor X, pitch (X) -> cursor Y with deadzone + EMA smoothing.
 */
class AirMouseController(
    context: Context,
    private val hidController: BluetoothHidController,
    private val sensitivityProvider: () -> Float
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val gyroSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive.asStateFlow()

    val isAvailable: Boolean get() = gyroSensor != null

    private var smoothX = 0f
    private var smoothY = 0f
    private var remX = 0f
    private var remY = 0f
    private var lastTimestampNs = 0L

    fun toggle(): Boolean {
        return if (_isActive.value) {
            stop()
            false
        } else {
            start()
        }
    }

    fun start(): Boolean {
        val sensor = gyroSensor ?: return false
        if (_isActive.value) return true
        smoothX = 0f
        smoothY = 0f
        remX = 0f
        remY = 0f
        lastTimestampNs = 0L
        sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        _isActive.value = true
        return true
    }

    fun stop() {
        if (!_isActive.value) return
        sensorManager.unregisterListener(this)
        _isActive.value = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!_isActive.value || event.sensor.type != Sensor.TYPE_GYROSCOPE) return

        val now = event.timestamp
        if (lastTimestampNs == 0L) {
            lastTimestampNs = now
            return
        }
        val dt = ((now - lastTimestampNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastTimestampNs = now

        // Portrait hand-held orientation:
        // Turning phone right -> negative Z rotation (-values[2]) -> positive X cursor
        // Tilting phone up -> positive X rotation (values[0]) -> negative Y cursor
        val rawYaw = -event.values[2]
        val rawPitch = -event.values[0]

        val deadzone = 0.028f
        val yaw = if (abs(rawYaw) < deadzone) 0f else rawYaw
        val pitch = if (abs(rawPitch) < deadzone) 0f else rawPitch

        // EMA low-pass filter for buttery smooth pointing without hand tremor
        val alpha = 0.48f
        smoothX += alpha * (yaw - smoothX)
        smoothY += alpha * (pitch - smoothY)

        val gain = 520f * sensitivityProvider()
        remX += smoothX * dt * gain
        remY += smoothY * dt * gain

        val sendX = truncate(remX).toInt()
        val sendY = truncate(remY).toInt()
        if (sendX != 0 || sendY != 0) {
            remX -= sendX
            remY -= sendY
            hidController.mouseMove(sendX, sendY)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
