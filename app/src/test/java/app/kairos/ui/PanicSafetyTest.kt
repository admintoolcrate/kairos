package app.kairos.ui

import android.app.Instrumentation
import android.content.Context
import android.content.Intent
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import app.kairos.R
import app.kairos.data.Prefs
import app.kairos.panic.PanicActivity
import app.kairos.ui.theme.MotionPref
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

/** The promises panic help makes, checked on the real activity. */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "w393dp-h852dp-xxhdpi")
class PanicSafetyTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createEmptyComposeRule()

    @Inject lateinit var prefs: Prefs

    @Before fun setUp() {
        hilt.inject()
        compose.mainClock.autoAdvance = false
    }

    private fun launch(): ActivityScenario<PanicActivity> =
        ActivityScenario.launch<PanicActivity>(PanicActivity.intent(ApplicationProvider.getApplicationContext()))
            .also { compose.settle() }

    @Test fun `panic opens straight to breathing even with app lock on`() {
        prefs.lockWithPin()
        launch()
        compose.onNodeWithText("Breathe with the circle").assertExists()
        compose.onAllNodesWithText("Locked").assertCountEquals(0)
        compose.onAllNodesWithText("PIN").assertCountEquals(0)
    }

    @Test fun `call link opens choices and a new panic intent returns to breathing`() {
        prefs.lockWithPin()
        val scenario = ActivityScenario.launch<PanicActivity>(
            PanicActivity.callIntent(ApplicationProvider.getApplicationContext()),
        )
        compose.settle()
        compose.onNodeWithText("Call someone").assertExists()
        scenario.onActivity { activity ->
            Instrumentation().callActivityOnNewIntent(activity, PanicActivity.intent(activity))
        }
        compose.settle()
        compose.onNodeWithText("Breathe with the circle").assertExists()
    }

    @Test fun `launcher panic shortcut targets breathing with the lock on and motion reduced`() {
        prefs.lockWithPin()
        runBlocking {
            prefs.update { it.copy(motion = MotionPref.Reduced) }
        }
        val context = ApplicationProvider.getApplicationContext<Context>()
        val androidNs = "http://schemas.android.com/apk/res/android"
        val intent = context.resources.getXml(R.xml.shortcuts).use { xml ->
            var panic = false
            while (xml.next() != XmlPullParser.END_DOCUMENT) {
                if (xml.eventType != XmlPullParser.START_TAG) continue
                if (xml.name == "shortcut") panic = xml.getAttributeValue(androidNs, "shortcutId") == "panic"
                if (panic && xml.name == "intent") {
                    return@use Intent(xml.getAttributeValue(androidNs, "action"))
                        .setClassName(xml.getAttributeValue(androidNs, "targetPackage"), xml.getAttributeValue(androidNs, "targetClass"))
                }
            }
            error("Missing panic shortcut")
        }
        assertEquals(PanicActivity.intent(context).component, intent.component)
        ActivityScenario.launch<PanicActivity>(intent)
        compose.settle()
        compose.onNode(SemanticsMatcher.expectValue(
            SemanticsProperties.LiveRegion,
            LiveRegionMode.Polite,
        )).assertExists()
        compose.onNodeWithText("Breathe with the circle").assertExists()
    }

    @Test fun `with the lock on, panic help still opens and stays out of the app switcher`() {
        prefs.lockWithPin()
        val scenario = launch()
        compose.onNodeWithText("Breathe with the circle").assertExists()
        var secure = false
        scenario.onActivity { secure = it.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE != 0 }
        assertTrue(secure)
    }

    @Test fun `panic help never waits behind the opening cover`() {
        runBlocking { prefs.update { it.copy(coverAtStart = true) } }
        launch()
        compose.onNodeWithText("Breathe with the circle").assertExists()
        compose.onAllNodes(androidx.compose.ui.test.hasContentDescription("Calm tools for hard moments", substring = true)).assertCountEquals(0)
    }

    private fun vibrator(): org.robolectric.shadows.ShadowVibrator {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = context.getSystemService(android.os.VibratorManager::class.java)
        return org.robolectric.Shadows.shadowOf(manager.defaultVibrator)
    }

    @Test fun `gentle taps can be enabled mid breath without replaying the last turn`() {
        val motor = vibrator()
        motor.setHasVibrator(true)
        runBlocking { prefs.update { it.copy(haptics = false) } }
        launch()
        val hint = hasText("rest your thumb", substring = true)
        compose.onNode(hint).assertDoesNotExist()
        compose.mainClock.advanceTimeBy(4_500)
        compose.onNodeWithText("Breathe out").assertExists()
        assertEquals(null, motor.vibrationAttributesFromLastVibration)
        runBlocking { prefs.update { it.copy(haptics = true) } }
        compose.settle()
        compose.onNode(hint).assertExists()
        assertEquals(null, motor.vibrationAttributesFromLastVibration)
        compose.mainClock.advanceTimeBy(5_500)
        compose.onNodeWithText("Breathe in").assertExists()
        assertTrue(motor.vibrationAttributesFromLastVibration != null)
    }

    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    @Test fun `the whole touch hint fits above the fixed controls on a short phone`() {
        vibrator().setHasVibrator(true)
        launch()
        val hint = compose.onNode(hasText("rest your thumb", substring = true)).getUnclippedBoundsInRoot()
        val controls = compose.onNodeWithText("I'm okay now").getUnclippedBoundsInRoot()
        val next = compose.onNodeWithText("Next: grounding").getUnclippedBoundsInRoot()
        assertTrue(hint.bottom <= next.top)
        assertTrue(next.bottom <= controls.top)
    }

    @Test fun `without a vibrator the visual guide still opens without a tap hint`() {
        vibrator().setHasVibrator(false)
        launch()
        compose.onNode(hasText("rest your thumb", substring = true)).assertDoesNotExist()
        compose.onNodeWithText("Breathe in").assertExists()
    }

    @Test fun `breathing only ever says in or out, never hold`() {
        launch()
        val seen = mutableSetOf<String>()
        repeat(120) { // 30 seconds: three full 4-in, 6-out breaths
            compose.mainClock.advanceTimeBy(250)
            listOf("Breathe in", "Breathe out").forEach { w ->
                if (compose.onAllNodesWithText(w).fetchSemanticsNodes().isNotEmpty()) seen += w
            }
            compose.onAllNodes(hasText("Hold", substring = true)).assertCountEquals(0)
        }
        assertEquals(setOf("Breathe in", "Breathe out"), seen)
        compose.onNodeWithText("In for 4, out for 6. No need to hold.").assertExists()
    }

    @Test fun `grounding walks all fifteen prompts, one per screen`() {
        launch()
        compose.onNodeWithText("Ground").performClick()
        compose.settle()
        compose.onNodeWithText("Name something you can see.").assertExists()
        compose.onNodeWithText("1 of 5 things you can see").assertExists()
        repeat(15) {
            compose.onNodeWithText("Next").performClick()
            compose.settle(2)
        }
        compose.onNodeWithText("You noticed what's around you. You are here, right now.").assertExists()
    }

    @Test fun `call page always offers emergency services and reassurance cards are there`() {
        launch()
        compose.onNodeWithText("Call").performClick()
        compose.settle()
        compose.onNode(hasText("Emergency services", substring = true)).assertExists()
        compose.onNodeWithText("If you have chest pain or trouble breathing, call emergency services.").assertExists()
        compose.onNodeWithText("Words").performClick()
        compose.settle()
        compose.onNodeWithText("Breathe out slowly. Longer out than in.").assertExists()
    }

    @Test fun `call page shows the line for the country the person chose`() {
        runBlocking { prefs.update { it.copy(regionOverride = "AU") } }
        launch()
        compose.onNodeWithText("Call").performClick()
        compose.settle()
        compose.onNode(hasText("Lifeline", substring = true)).assertExists()
        compose.onNode(hasText("Emergency services · 000", substring = true)).assertExists()
        // One calm note instead of per-line hours or costs.
        compose.onNodeWithText(app.kairos.panic.SUPPORT_LINE_NOTE).assertExists()
    }

    @Test fun `check-in afterwards can be skipped and then panic help closes`() {
        var activity: PanicActivity? = null
        launch().onActivity { activity = it }
        compose.onNodeWithText("I'm okay now").performClick()
        compose.settle()
        compose.onNodeWithText("How strong does it feel now?").assertExists()
        compose.onNodeWithText("Skip").performClick()
        compose.settle()
        assertTrue(activity!!.isFinishing)
    }
}
