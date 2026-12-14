package app.kairos.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A settings file that can't be read must never stop panic help, the tile or the widget. */
class PrefsTest {
    private class Unreadable : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow { throw CorruptionException("damaged file") }
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            throw CorruptionException("damaged file")
    }

    private val prefs = Prefs(Unreadable())

    @Test fun `an unreadable file gives the built-in settings`() = runBlocking {
        assertEquals(Settings(), prefs.settings.first())
        assertEquals(Settings(), prefs.current())
    }

    @Test fun `the tile falls back to panic help when the last mode can't be read`() = runBlocking {
        assertNull(prefs.lastUsedMode()) // null means "open panic help" to the tile
    }

    @Test fun `an unreadable file keeps the screen out of the app switcher`() = runBlocking {
        assertTrue(prefs.hideScreen.first())
    }
}
