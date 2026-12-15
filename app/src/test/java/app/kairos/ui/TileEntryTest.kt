package app.kairos.ui

import android.app.PendingIntent
import android.service.quicksettings.TileService
import app.kairos.entry.KairosTileService
import app.kairos.panic.PanicActivity
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowTileService

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = HiltTestApplication::class, shadows = [TileEntryTest.SystemTile::class])
class TileEntryTest {
    // Robolectric's built-in shadow handles only the pre-34 Intent overload.
    @Implements(TileService::class)
    class SystemTile : ShadowTileService() {
        lateinit var request: PendingIntent

        @Implementation
        protected fun startActivityAndCollapse(intent: PendingIntent) {
            request = intent
        }
    }

    @Test fun `tapping the locked tile asks for breathing without unlocking`() {
        val service = Robolectric.setupService(KairosTileService::class.java)
        val system = Shadow.extract<SystemTile>(service)
        system.setLocked(true)
        service.onClick()
        assertTrue(service.isLocked)
        val actual = shadowOf(system.request).savedIntent
        assertEquals(PanicActivity.intent(service).component, actual.component)
        assertEquals("app.kairos.PANIC", actual.action)
    }
}
