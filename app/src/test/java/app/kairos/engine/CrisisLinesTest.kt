package app.kairos.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CrisisLinesTest {
    @Test fun `known region gives its line and emergency number`() {
        val us = CrisisLines.resolve("us")
        assertEquals("988", us.line!!.number)
        assertEquals("911", us.emergencyNumber)
        assertTrue(us.known)
        assertFalse(us.isOverride)

        assertEquals("999", CrisisLines.resolve("GB").emergencyNumber)
        assertEquals("000", CrisisLines.resolve("AU").emergencyNumber)
    }

    @Test fun `user override always wins`() {
        val mine = CrisisLine("My therapist's out-of-hours line", "+44 20 7946 0000")
        val r = CrisisLines.resolve("US", mine)
        assertEquals(mine, r.line)
        assertTrue(r.isOverride)
        assertEquals("911", r.emergencyNumber)
    }

    @Test fun `blank override is ignored`() {
        assertEquals("988", CrisisLines.resolve("US", CrisisLine("x", "  ")).line!!.number)
    }

    @Test fun `unknown region falls back to 112 and asks the user`() {
        val r = CrisisLines.resolve("ZZ")
        assertNull(r.line)
        assertFalse(r.known)
        assertEquals("112", r.emergencyNumber)
        assertFalse(CrisisLines.resolve(null).known)
        assertNull(CrisisLines.resolve("USA").region)
    }

    @Test fun `override works for unknown regions`() {
        val r = CrisisLines.resolve(null, CrisisLine("Friend", "123"))
        assertTrue(r.known)
    }

    @Test fun `every table entry has a dialable number`() {
        CrisisLines.table.forEach { (code, region) ->
            assertEquals(2, code.length)
            assertTrue(code, CrisisLines.dialable(region.emergency).isNotEmpty())
            assertTrue(code, CrisisLines.dialable(region.line!!.number).isNotEmpty())
        }
    }

    @Test fun `countries are named in the person's language and sorted by name`() {
        val en = java.util.Locale.UK
        assertEquals("United Kingdom", CrisisLines.countryName("GB", en))
        val names = CrisisLines.countries(en).map { CrisisLines.countryName(it, en) }
        assertEquals(names.sorted(), names)
        assertEquals(CrisisLines.table.size, names.size)
        assertEquals("Deutschland", CrisisLines.countryName("DE", java.util.Locale.GERMAN))
    }

    @Test fun `somewhere else falls back to 112 and asks for a line`() {
        val r = CrisisLines.resolve(CrisisLines.ELSEWHERE)
        assertFalse(r.known)
        assertEquals("112", r.emergencyNumber)
        assertFalse(CrisisLines.ELSEWHERE in CrisisLines.table)
    }

    @Test fun `a country's line can follow the phone's language`() {
        assertEquals("1813", CrisisLines.resolve("BE", language = "nl").line!!.number)
        assertEquals("0800 32 123", CrisisLines.resolve("BE", language = "fr").line!!.number)
        assertEquals("La Main Tendue", CrisisLines.resolve("CH", language = "fr").line!!.name)
        assertEquals("143", CrisisLines.resolve("CH", language = "it").line!!.number)
        assertEquals("Die Dargebotene Hand", CrisisLines.resolve("CH", language = "de").line!!.name)
        // The person's own line still wins.
        assertEquals("123", CrisisLines.resolve("BE", CrisisLine("Friend", "123"), language = "fr").line!!.number)
    }

    @Test fun `language lines are dialable and only for countries in the table`() {
        CrisisLines.byLanguage.forEach { (region, lines) ->
            assertTrue(region in CrisisLines.table)
            lines.values.forEach { assertTrue(CrisisLines.dialable(it.number).isNotEmpty()) }
        }
    }

    @Test fun `dialable strips spaces and keeps a leading plus`() {
        assertEquals("116123", CrisisLines.dialable("116 123"))
        assertEquals("+442079460000", CrisisLines.dialable(" +44 (20) 7946-0000"))
    }
}
