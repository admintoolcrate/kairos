package app.kairos.lock

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockTimerTest {
    private val minute = 60_000L

    @Test fun `immediately locks as soon as Kairos leaves the screen`() {
        val t = LockTimer()
        assertTrue(t.onStop(now = 0, graceMillis = 0))
        assertFalse(t.onStart(now = 10, graceMillis = 0))
    }

    @Test fun `a short trip away keeps it unlocked within the grace period`() {
        val t = LockTimer()
        assertFalse(t.onStop(now = 0, graceMillis = minute))
        assertFalse(t.onStart(now = minute - 1, graceMillis = minute))
    }

    @Test fun `a longer trip away locks on return`() {
        val t = LockTimer()
        assertFalse(t.onStop(now = 0, graceMillis = 5 * minute))
        assertTrue(t.onStart(now = 5 * minute, graceMillis = 5 * minute))
    }

    @Test fun `a picker Kairos opened itself never counts`() {
        val t = LockTimer()
        t.expectReturn()
        assertFalse(t.onStop(now = 0, graceMillis = 0))
        assertFalse(t.onStart(now = 10 * minute, graceMillis = 0))
        // The pass is used up: the next trip away counts again.
        assertTrue(t.onStop(now = 11 * minute, graceMillis = 0))
    }

    @Test fun `only the three family choices are offered`() {
        assertTrue(LockTimer.CHOICES_MINUTES == listOf(0, 1, 5))
        assertTrue(LockTimer.graceMillis(1) == minute)
        assertTrue(LockTimer.graceMillis(99) == 5 * minute)
    }
}
