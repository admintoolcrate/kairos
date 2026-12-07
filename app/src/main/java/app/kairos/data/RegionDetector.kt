package app.kairos.data

import android.content.Context
import android.telephony.TelephonyManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Which country the phone is in, without any location permission: the mobile network's country
 * first (it follows you when travelling), then the SIM's, then the language setting.
 * The person's own choice (Settings.regionOverride) always comes first; see [effective].
 */
@Singleton
class RegionDetector @Inject constructor(@ApplicationContext private val context: Context) {
    fun detect(): String? {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        return listOfNotNull(
            runCatching { tm?.networkCountryIso }.getOrNull(),
            runCatching { tm?.simCountryIso }.getOrNull(),
            Locale.getDefault().country,
        ).map { it.uppercase() }.firstOrNull { it.length == 2 }
    }

    /** The country to use: the person's choice if they made one, else the phone's. */
    fun effective(settings: Settings): String? = settings.regionOverride.ifBlank { detect() }
}
