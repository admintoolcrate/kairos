package app.kairos.ui

import android.app.Application
import android.view.View
import android.widget.FrameLayout
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.view.descendants
import androidx.glance.appwidget.compose
import androidx.test.core.app.ApplicationProvider
import app.kairos.data.Prefs
import app.kairos.entry.KairosWidget
import app.kairos.panic.PanicActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import javax.inject.Inject

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = HiltTestApplication::class)
class WidgetEntryTest {
    @get:Rule val hilt = HiltAndroidRule(this)
    @Inject lateinit var prefs: Prefs

    @Test fun `widget panic button targets breathing with app lock enabled`() {
        hilt.inject()
        prefs.lockWithPin()
        val app = ApplicationProvider.getApplicationContext<Application>()
        val remote = runBlocking {
            withTimeout(10_000) { KairosWidget().compose(app, size = DpSize(320.dp, 100.dp)) }
        }
        val host = FrameLayout(app)
        host.addView(remote.apply(app, host))
        val button = host.descendants.single { it.contentDescription == "Panic help" }
        // Glance can put the click listener on a wrapper around the labelled content.
        val target = generateSequence(button) { it.parent as? View }.first { it.isClickable }
        target.performClick()
        val started = checkNotNull(shadowOf(app).nextStartedActivity)
        assertEquals(PanicActivity.intent(app).component, started.component)
        assertEquals("app.kairos.PANIC", started.action)
    }
}
