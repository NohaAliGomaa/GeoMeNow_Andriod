package com.noha.geoarlearning.data.repository

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import com.noha.geoar.core.model.AngleMath
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Fuses rotation vector (preferred) with accelerometer + magnetometer fallback
 * to produce a stable device heading. Never emits NaN/Infinite values.
 */
class SensorRepository(
    context: Context
) {
    private val sensorManager =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE)
            as SensorManager

    private val rotationVector = FloatArray(5)
    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasRotationVector = false
    private var hasGravity = false
    private var hasGeomagnetic = false
    private var lastValidHeading: Double = 0.0
    private var hasValidHeading = false

    /**
     * Emits fused heading in degrees (0 = north, clockwise).
     * Always finite — invalid sensor frames are skipped or replaced with last-good.
     */
    fun observeFusedHeading(): Flow<Double> = callbackFlow {
        // Emit a safe default immediately so location combine() is not blocked forever.
        trySend(0.0)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        val copyLen = minOf(event.values.size, rotationVector.size)
                        System.arraycopy(event.values, 0, rotationVector, 0, copyLen)
                        hasRotationVector = true
                        emitHeadingIfValid()
                    }
                    Sensor.TYPE_GAME_ROTATION_VECTOR -> {
                        if (!hasRotationVector) {
                            val copyLen = minOf(event.values.size, rotationVector.size)
                            System.arraycopy(event.values, 0, rotationVector, 0, copyLen)
                            emitHeadingFromRotationVector(preferWorldNorth = false)
                        }
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        lowPass(gravity, event.values)
                        hasGravity = true
                        if (!hasRotationVector) emitHeadingIfValid()
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        lowPass(geomagnetic, event.values)
                        hasGeomagnetic = true
                        if (!hasRotationVector) emitHeadingIfValid()
                    }
                    Sensor.TYPE_GYROSCOPE -> {
                        // Gyro used only to refresh after we already have a heading basis.
                        if (hasValidHeading) emitHeadingIfValid()
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE) {
                    Log.w(TAG, "Sensor ${sensor?.name} accuracy UNRELIABLE")
                }
            }

            private fun emitHeadingIfValid() {
                val heading = computeHeading()
                if (heading != null) {
                    lastValidHeading = heading
                    hasValidHeading = true
                    trySend(heading)
                } else if (hasValidHeading) {
                    Log.w(TAG, "Raw heading invalid — reusing lastValid=$lastValidHeading")
                    trySend(lastValidHeading)
                } else {
                    Log.w(TAG, "Raw heading invalid and no fallback yet — emitting 0")
                    trySend(0.0)
                }
            }

            private fun emitHeadingFromRotationVector(preferWorldNorth: Boolean) {
                val heading = headingFromRotationVector(preferWorldNorth) ?: return
                lastValidHeading = heading
                hasValidHeading = true
                trySend(heading)
            }
        }

        val sensors = listOfNotNull(
            sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR),
            sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR),
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD),
            sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        )
        if (sensors.isEmpty()) {
            Log.e(TAG, "No orientation sensors available — heading stuck at 0°")
        }

        sensors.forEach { sensor ->
            sensorManager.registerListener(
                listener,
                sensor,
                SensorManager.SENSOR_DELAY_GAME
            )
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }.distinctUntilChanged { old, new ->
        AngleMath.isValidDegrees(old) &&
            AngleMath.isValidDegrees(new) &&
            kotlin.math.abs(old - new) < 0.5
    }

    private fun computeHeading(): Double? {
        headingFromRotationVector(preferWorldNorth = true)?.let { return it }
        return headingFromAccelMag()
    }

    private fun headingFromRotationVector(preferWorldNorth: Boolean): Double? {
        if (!hasRotationVector && preferWorldNorth) return null
        return runCatching {
            SensorManager.getRotationMatrixFromVector(rotationMatrix, rotationVector)
            if (!rotationMatrix.all { it.isFinite() }) {
                Log.w(TAG, "Rotation matrix contains non-finite values")
                return@runCatching null
            }
            SensorManager.getOrientation(rotationMatrix, orientationAngles)
            val azimuth = orientationAngles[0]
            if (!AngleMath.isValidDegrees(azimuth)) {
                Log.w(TAG, "Raw sensor azimuth invalid: $azimuth")
                return@runCatching null
            }
            val degrees = Math.toDegrees(azimuth.toDouble())
            val normalized = AngleMath.normalizeDegrees(degrees)
            if (normalized == null) {
                Log.w(TAG, "Normalized heading invalid from degrees=$degrees")
            } else {
                // Valid rotation-vector heading.
            }
            normalized
        }.getOrNull()
    }

    private fun headingFromAccelMag(): Double? {
        if (!hasGravity || !hasGeomagnetic) return null
        return runCatching {
            val success = SensorManager.getRotationMatrix(
                rotationMatrix, null, gravity, geomagnetic
            )
            if (!success) {
                Log.w(TAG, "Accel+mag getRotationMatrix failed")
                return@runCatching null
            }
            SensorManager.getOrientation(rotationMatrix, orientationAngles)
            val azimuth = orientationAngles[0]
            if (!AngleMath.isValidDegrees(azimuth)) {
                Log.w(TAG, "Accel+mag azimuth invalid: $azimuth")
                return@runCatching null
            }
            val degrees = Math.toDegrees(azimuth.toDouble())
            AngleMath.normalizeDegrees(degrees)
        }.getOrNull()
    }

    private fun lowPass(target: FloatArray, values: FloatArray) {
        val n = minOf(target.size, values.size)
        for (i in 0 until n) {
            if (!values[i].isFinite()) continue
            target[i] = ALPHA * values[i] + (1f - ALPHA) * target[i]
        }
    }

    private companion object {
        const val TAG = "HeadingPipeline"
        const val ALPHA = 0.15f
    }
}
