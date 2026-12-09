package app.ehrenamtskarte.backend.cards

import app.ehrenamtskarte.backend.graphql.cards.utils.daysSinceEpochToDate
import app.ehrenamtskarte.backend.graphql.cards.utils.isOnOrBeforeToday
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

internal class ValidityPeriodUtilTest {
    private val timezone = TimeZone.of("Europe/Berlin")

    private fun clockWithTime(year: Int, month: Int, dayOfMonth: Int, hour: Int, minute: Int): Clock {
        // Europe/Berlin == +1 Offset
        val instant = LocalDateTime(year, month, dayOfMonth, hour, minute).toInstant(UtcOffset(hours = 1))
        return object : Clock {
            override fun now(): Instant = instant
        }
    }

    @Test
    fun epochWithEpochExpiration() {
        // On 1970-01-01 no card is valid. We exclude this day because it corresponds to day == 0.

        val clock = clockWithTime(1970, 1, 1, 0, 0)
        assertFalse(isOnOrBeforeToday(daysSinceEpochToDate(0L), timezone, clock))
    }

    @Test
    fun threeDaysAfterEpochWithLaterExpiration() {
        val clock = clockWithTime(1970, 1, 7, 0, 0)
        assertFalse(isOnOrBeforeToday(daysSinceEpochToDate(5L), timezone, clock))
    }

    @Test
    fun sameDays() {
        val clock = clockWithTime(1970, 1, 6, 0, 0)
        assertTrue(isOnOrBeforeToday(daysSinceEpochToDate(5L), timezone, clock))
    }

    @Test
    fun oneDayAfterEpochWithLaterExpiration() {
        val clock = clockWithTime(1970, 1, 2, 0, 0)
        assertTrue(isOnOrBeforeToday(daysSinceEpochToDate(5L), timezone, clock))
    }

    @Test
    fun twoDaysBeforeEpochWithLaterExpiration() {
        val clock = clockWithTime(1969, 12, 29, 0, 0)
        assertTrue(isOnOrBeforeToday(daysSinceEpochToDate(1L), timezone, clock))
    }

    @Test
    fun beforeMidnight() {
        val clock = clockWithTime(1970, 1, 6, 23, 30)
        assertTrue(isOnOrBeforeToday(daysSinceEpochToDate(5L), timezone, clock))
    }

    @Test
    fun afterMidnight() {
        val clock = clockWithTime(1970, 1, 7, 0, 30)
        assertFalse(isOnOrBeforeToday(daysSinceEpochToDate(5L), timezone, clock))
    }

    @Test
    fun randomDayIsConformantWithAdministrationFrontend() {
        // Values taken from administration frontend
        val clock = clockWithTime(2080, 12, 7, 15, 30)
        assertTrue(isOnOrBeforeToday(daysSinceEpochToDate(40518), timezone, clock))
    }

    @Test
    fun randomDay() {
        // 30304 was defined in DayUtilTest.kt
        // "2052, 12, 20" was calculated here and is copied to day.test.ts
        val clock = clockWithTime(2052, 12, 20, 0, 0)
        assertTrue(isOnOrBeforeToday(daysSinceEpochToDate(30304), timezone, clock))
    }

    @Test
    fun testSanityAboutTime() {
        val epochZero = 0L
        val epochZeroDate = Instant.fromEpochSeconds(epochZero).toLocalDateTime(TimeZone.UTC)

        // 50k days
        val dayCount = 50000L

        val someDayDate = Instant.fromEpochSeconds(epochZero + dayCount * 24L * 60L * 60L)
            .toLocalDateTime(TimeZone.UTC)

        val someDayDateAlternative = LocalDateTime(
            epochZeroDate.date.plus(dayCount, DateTimeUnit.DAY),
            epochZeroDate.time,
        )

        assertEquals(someDayDate, someDayDateAlternative)

        val zone = TimeZone.of("Europe/Berlin")

        assertEquals(someDayDate.toInstant(zone), someDayDateAlternative.toInstant(zone))
    }
}
