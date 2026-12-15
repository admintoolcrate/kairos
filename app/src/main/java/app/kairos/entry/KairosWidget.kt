package app.kairos.entry

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import app.kairos.MainActivity
import app.kairos.panic.PanicActivity
import app.kairos.data.Prefs
import app.kairos.data.Settings
import app.kairos.ui.theme.Mono
import app.kairos.ui.theme.ThemeMode
import androidx.compose.ui.graphics.Color
import androidx.glance.appwidget.updateAll
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import androidx.glance.unit.ColorProvider as FixedColour

/**
 * Two big buttons on the home screen, each one tap from the right place. Drawn the family way
 * (docs/family-look.md): the theme's page colour, as see-through as Settings says, each button
 * on the accent theme's tint with ink text, 10 dp corners, the system sans (widgets can't load
 * Geist). Reads cached settings only; falls back to the defaults.
 */
class KairosWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Single

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Deps {
        fun prefs(): Prefs
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val urge = MainActivity.urgeIntent(context)
        val panic = PanicActivity.intent(context)
        val settings = runCatching { EntryPointAccessors.fromApplication(context, Deps::class.java).prefs().current() }
            .getOrNull() ?: Settings()
        val opacity = 1f - settings.widgetTransparency.coerceIn(0, 100) / 100f
        fun follow(day: Color, night: Color): androidx.glance.unit.ColorProvider = when (settings.theme) {
            ThemeMode.System -> ColorProvider(day = day, night = night)
            ThemeMode.Light -> FixedColour(day)
            ThemeMode.Dark -> FixedColour(night)
        }
        provideContent {
            val page = follow(Mono.Page.copy(alpha = opacity), Mono.NightPage.copy(alpha = opacity))
            val card = follow(settings.accent.tint(false).copy(alpha = opacity), settings.accent.tint(true).copy(alpha = opacity))
            val ink = follow(Mono.Ink, Mono.NightInk)
            val muted = follow(Mono.Muted, Mono.NightMuted)
            Row(
                GlanceModifier.fillMaxSize().background(page).cornerRadius(14.dp).padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Cell("An urge", "Ride it out", card, ink, muted,
                    GlanceModifier.defaultWeight().clickable(actionStartActivity(urge))
                        .semantics { contentDescription = "Ride out an urge" })
                Spacer(GlanceModifier.width(6.dp))
                Cell("Panic", "Breathe with me", card, ink, muted,
                    GlanceModifier.defaultWeight().clickable(actionStartActivity(panic))
                        .semantics { contentDescription = "Panic help" })
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun Cell(
        title: String,
        sub: String,
        bg: androidx.glance.unit.ColorProvider,
        ink: androidx.glance.unit.ColorProvider,
        muted: androidx.glance.unit.ColorProvider,
        modifier: GlanceModifier,
    ) {
        Box(modifier.fillMaxHeight().background(bg).cornerRadius(10.dp).padding(12.dp), contentAlignment = Alignment.CenterStart) {
            Column {
                Text(title, style = TextStyle(color = ink, fontSize = 20.sp, fontWeight = FontWeight.Medium))
                Text(sub, style = TextStyle(color = muted, fontSize = 13.sp))
            }
        }
    }

    companion object {
        /** Redraws the widget after a setting it shows has changed. */
        suspend fun refresh(context: Context) {
            runCatching { KairosWidget().updateAll(context) }
        }
    }
}

class KairosWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KairosWidget()
}
