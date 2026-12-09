package app.kairos.lock

/**
 * When an unlocked Kairos locks again (docs/family-look.md, "Settings": Lock after
 * Immediately, 1 minute or 5 minutes). Pure logic, so it can be tested on the JVM.
 *
 * A trip out that Kairos started itself (a file picker, the contacts picker, a web page)
 * never counts. Times come from a monotonic clock, so changing the phone's clock can't
 * stretch the grace period.
 */
class LockTimer {
    private var stoppedAt: Long? = null
    private var expectingReturn = false

    /** Call before Kairos opens another app on purpose. */
    fun expectReturn() { expectingReturn = true }

    /** Kairos went to the background. Returns true if it should lock now. */
    fun onStop(now: Long, graceMillis: Long): Boolean {
        if (expectingReturn) { expectingReturn = false; stoppedAt = null; return false }
        if (graceMillis <= 0) { stoppedAt = null; return true }
        stoppedAt = now
        return false
    }

    /** Kairos came back. Returns true if it was away long enough to lock. */
    fun onStart(now: Long, graceMillis: Long): Boolean {
        val at = stoppedAt ?: return false
        stoppedAt = null
        return now - at >= graceMillis
    }

    companion object {
        /** The family's three choices, in minutes. */
        val CHOICES_MINUTES = listOf(0, 1, 5)

        fun graceMillis(minutes: Int): Long = minutes.coerceIn(0, 5) * 60_000L
    }
}
