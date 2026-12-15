package app.kairos.ui

import android.content.Intent
import android.os.Looper
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import app.kairos.MainActivity
import app.kairos.data.Prefs
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration
import javax.inject.Inject

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "w393dp-h852dp-xxhdpi")
class MainFlowTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createEmptyComposeRule()

    @Inject lateinit var prefs: Prefs
    @Inject lateinit var sessions: app.kairos.data.SessionRepository

    @Before fun setUp() {
        hilt.inject()
        compose.mainClock.autoAdvance = false
    }

    private fun launch(): ActivityScenario<MainActivity> =
        ActivityScenario.launch<MainActivity>(Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java))
            .also { compose.settle() }

    private fun ActivityScenario<MainActivity>.secure(): Boolean {
        var secure = false
        onActivity { secure = it.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE != 0 }
        return secure
    }

    @Test fun `first launch shows the disclaimer, which can't be skipped`() {
        launch()
        compose.onNodeWithText("Next").performClick()
        compose.settle()
        compose.onNodeWithText("Before you start").assertExists()
        compose.onNode(hasText("isn't medical care", substring = true)).assertExists()
        compose.onNode(hasText("chest pain, trouble breathing", substring = true)).assertExists()
        compose.onNode(hasText("call your local emergency number", substring = true)).assertExists()
        compose.onAllNodesWithText("Skip for now").assertCountEquals(0)
        compose.onNodeWithText("I understand").performClick()
        compose.settle()
        compose.onNodeWithText("Make it yours").assertDoesNotExist()
    }

    @Test fun `panic help is one tap away before any setup`() {
        val scenario = launch()
        compose.onNodeWithText("Go straight to panic help").performClick(); compose.settle()
        var started: Intent? = null
        scenario.onActivity { started = shadowOf(it).nextStartedActivity }
        assertEquals(app.kairos.panic.PanicActivity::class.java.name, started?.component?.className)
        // Onboarding is still there for later.
        assertEquals(false, runBlocking { prefs.current().onboardingDone })
    }

    @Test fun `onboarding asks where you are and remembers it for the Call page`() {
        launch()
        compose.onNodeWithText("Next").performClick(); compose.settle()
        compose.onNodeWithText("I understand").performClick(); compose.settle()
        compose.onNodeWithText("Where are you?").assertExists()
        compose.onNode(hasText("doesn't use your location", substring = true)).assertExists()
        // performScrollTo would wait forever on the manual test clock; use the row's click action.
        compose.onNodeWithTag("country-GB").performSemanticsAction(SemanticsActions.OnClick); compose.settle()
        compose.onNode(hasText("Samaritans", substring = true)).assertExists()
        compose.onNode(hasText("Emergency services: 999", substring = true)).assertExists()
        compose.onNodeWithText("Continue").performClick(); compose.settle()
        compose.onNodeWithText("Make it yours").assertExists()
        assertEquals("GB", runBlocking { prefs.current().regionOverride })
    }

    @Test fun `skipping the country question keeps the phone's country`() {
        launch()
        compose.onNodeWithText("Next").performClick(); compose.settle()
        compose.onNodeWithText("I understand").performClick(); compose.settle()
        compose.onNodeWithText("Skip for now").performClick(); compose.settle()
        compose.onNodeWithText("Make it yours").assertExists()
        assertEquals("", runBlocking { prefs.current().regionOverride })
    }

    @Test fun `an urge shortcut skips the opening cover`() {
        prefs.skipOnboarding()
        kotlinx.coroutines.runBlocking { prefs.update { it.copy(coverAtStart = true) } }
        ActivityScenario.launch<MainActivity>(MainActivity.urgeIntent(ApplicationProvider.getApplicationContext(), 10))
        compose.settle()
        compose.onNodeWithText("Riding it out").assertExists()
        compose.onAllNodes(androidx.compose.ui.test.hasContentDescription("Calm tools for hard moments", substring = true)).assertCountEquals(0)
    }

    @Test fun `from the launcher the cover shows only when asked for, and a tap opens Kairos`() {
        prefs.skipOnboarding()
        kotlinx.coroutines.runBlocking { prefs.update { it.copy(coverAtStart = true) } }
        val launcher = Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java)
            .setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        ActivityScenario.launch<MainActivity>(launcher)
        compose.settle()
        val cover = androidx.compose.ui.test.hasContentDescription("Calm tools for hard moments", substring = true)
        compose.onAllNodes(cover).assertCountEquals(1)
        compose.onNode(cover).performSemanticsAction(SemanticsActions.OnClick)
        compose.settle(10)
        compose.onAllNodes(cover).assertCountEquals(0)
        compose.onNodeWithText("Panic help").assertExists()
    }

    @Config(qualifiers = "w320dp-h568dp-xxhdpi", fontScale = 2f)
    @Test fun `large text keeps both doors actionable and history protected`() {
        prefs.skipOnboarding()
        prefs.lockWithPin()
        launch()
        compose.onNodeWithText("Ride out an urge").assertHasClickAction()
        compose.onNodeWithText("Panic help").assertHasClickAction()
        compose.onNodeWithText("Call someone you trust").assertHasClickAction()
        compose.onNodeWithContentDescription("History").performClick()
        compose.settle()
        compose.onNodeWithText("Locked").assertExists()
    }

    @Test fun `locked home opens breathing directly`() {
        prefs.skipOnboarding()
        prefs.lockWithPin()
        val scenario = launch()
        compose.onNodeWithText("Panic help").performClick()
        scenario.onActivity {
            val started = shadowOf(it).nextStartedActivity
            assertEquals(app.kairos.panic.PanicActivity::class.java.name, started.component?.className)
            assertEquals("app.kairos.PANIC", started.action)
        }
    }

    @Test fun `app lock guards settings but never home or urge mode`() {
        prefs.skipOnboarding()
        prefs.lockWithPin()
        launch()
        compose.onNodeWithText("Panic help").assertExists()
        compose.onAllNodesWithText("Locked").assertCountEquals(0)

        compose.onNodeWithText("Ride out an urge").performClick()
        compose.settle()
        compose.onNodeWithText("Ride it out").assertExists()
        compose.onAllNodesWithText("Locked").assertCountEquals(0)
    }

    @Test fun `settings ask for the pin, gently, and open with the right one`() {
        prefs.skipOnboarding()
        prefs.lockWithPin()
        launch()
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.settle()
        compose.onNodeWithText("Locked").assertExists()
        compose.onNode(hasSetTextAction()).performTextInput("1111")
        compose.onNodeWithText("Unlock").performClick()
        compose.settle()
        compose.onNodeWithText("That PIN didn't match. Try again.").assertExists()
        compose.onNode(hasSetTextAction()).performTextInput(TEST_PIN)
        compose.onNodeWithText("Unlock").performClick()
        compose.settle()
        compose.onNodeWithText("Your words").assertExists()
    }

    @Test fun `an urge timer runs out quietly and asks, without requiring, how it went`() {
        prefs.skipOnboarding()
        launch()
        compose.onNodeWithText("Ride out an urge").performClick()
        compose.settle()
        compose.onNodeWithText("Start").performClick()
        compose.settle()
        compose.onNodeWithText("Riding it out").assertExists()
        compose.onNodeWithText("10:00").assertExists()

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMinutes(10))
        compose.settle()
        compose.onNodeWithText("You gave it time").assertExists()
        compose.onNodeWithText("The time is up. How is the urge now?").assertExists()
        compose.onNodeWithText("Five more minutes").assertExists()

        compose.onNodeWithText("How did it go?").performClick()
        compose.settle()
        compose.onNodeWithText("Did the urge pass?").assertExists()
        compose.onNodeWithText("It passed").performClick()
        compose.settle()
        compose.onNodeWithText("How strong does it feel now?").assertExists()
        compose.onNodeWithText("Skip").performClick()
        compose.settle()
        compose.onNodeWithText("It passed.").assertExists()
    }

    @Test fun `an urge left at the question still counts as given time`() {
        prefs.skipOnboarding()
        val scenario = launch()
        compose.onNodeWithText("Ride out an urge").performClick(); compose.settle()
        compose.onNodeWithText("Start").performClick(); compose.settle()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMinutes(10))
        compose.settle()
        compose.onNodeWithText("How did it go?").performClick(); compose.settle()
        compose.onNodeWithText("Did the urge pass?").assertExists()
        // No answer: the person just goes back.
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.settle(20)
        val urge = runBlocking { sessions.history.first() }.single { it.mode == app.kairos.data.Mode.Urge }
        assertTrue(urge.endedAt != null)
        assertEquals(null, urge.outcome)
        assertEquals(10, urge.plannedMinutes)
    }

    @Test fun `hide in recent apps blanks the switcher, and the app lock keeps it on`() {
        prefs.skipOnboarding()
        val scenario = launch()
        assertEquals(false, scenario.secure())
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.settle()
        compose.onNodeWithText("Hide in recent apps").performSemanticsAction(SemanticsActions.OnClick)
        compose.settle()
        assertEquals(true, scenario.secure())
        runBlocking { prefs.update { it.copy(hideInRecents = false) } }
        compose.settle()
        assertEquals(false, scenario.secure())

        prefs.lockWithPin()
        compose.settle()
        assertEquals(true, scenario.secure())
    }

    @Test fun `with the lock on, Privacy offers Lock after and keeps recents hidden`() {
        prefs.skipOnboarding()
        prefs.lockWithPin()
        launch()
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.settle()
        compose.onNode(hasSetTextAction()).performTextInput(TEST_PIN)
        compose.onNodeWithText("Unlock").performClick()
        compose.settle()
        compose.onNodeWithText("Always on while the app lock is on.").assertExists()
        compose.onNodeWithText("App lock").performSemanticsAction(SemanticsActions.OnClick)
        compose.settle()
        compose.onNodeWithText("1 minute").performSemanticsAction(SemanticsActions.OnClick)
        compose.settle()
        assertEquals(1, runBlocking { prefs.current() }.lockAfterMinutes)
    }
}
