package dev.incog.choptorch

import android.hardware.Sensor
import android.hardware.SensorManager

/**
 * The accelerometer used while the phone sleeps: a wake-up variant with a hardware buffer (FIFO),
 * so the sensor hub keeps sampling while the CPU is suspended and wakes it only to deliver a batch.
 * See https://source.android.com/docs/core/interaction/sensors/batching
 */
object SleepSensor {
    /** Longest time readings wait in the sensor hub: the most the torch can lag with the screen off. */
    const val MAX_LATENCY_US = 300_000

    /** The wake-up accelerometer, if this phone can batch its readings; null otherwise. */
    fun find(sm: SensorManager): Sensor? =
        sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER, true)
            ?.takeIf { it.isWakeUpSensor && it.fifoMaxEventCount > 0 }

    fun describe(s: Sensor): String = "${s.name}, buffer ${s.fifoMaxEventCount} readings"
}
