package dev.incog.choptorch

/** When the service listens for the gesture. Pure logic, so it can be tested without a phone. */
object ListenPolicy {
    /**
     * @param screenOn the display is on
     * @param keyguardLocked the lock screen is showing (KeyguardManager.isKeyguardLocked)
     * @param onlyLocked the "Only when locked" setting
     * @param screenOffAllowed the "Work with screen off" setting
     */
    fun shouldListen(screenOn: Boolean, keyguardLocked: Boolean, onlyLocked: Boolean, screenOffAllowed: Boolean): Boolean {
        if (!screenOn && !screenOffAllowed) return false
        if (!onlyLocked) return true
        // "Locked" = screen off, or the lock screen is showing. Unlocked and in use = paused.
        return !screenOn || keyguardLocked
    }

    /** How the accelerometer is read. */
    enum class SensorMode {
        /** Not listening. */
        OFF,
        /** Screen on: every reading delivered at once. The CPU is awake anyway. */
        LIVE,
        /**
         * Screen off, phone may sleep: the sensor hub collects readings in its buffer and wakes
         * the CPU a few times a second to hand them over. No wake lock.
         */
        BATCHED,
        /** Screen off without batching: a partial wake lock keeps the CPU awake for the sensor. */
        AWAKE,
    }

    /**
     * @param listen result of [shouldListen]
     * @param sleepAllowed the "Let the phone sleep" setting
     * @param batchingAvailable the phone has a wake-up accelerometer with a hardware buffer
     */
    fun sensorMode(listen: Boolean, screenOn: Boolean, sleepAllowed: Boolean, batchingAvailable: Boolean): SensorMode = when {
        !listen -> SensorMode.OFF
        screenOn -> SensorMode.LIVE
        sleepAllowed && batchingAvailable -> SensorMode.BATCHED
        else -> SensorMode.AWAKE
    }
}
