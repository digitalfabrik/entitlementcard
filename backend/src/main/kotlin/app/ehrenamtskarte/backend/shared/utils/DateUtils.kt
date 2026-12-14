package app.ehrenamtskarte.backend.shared.utils

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant

fun dateStringToStartOfDayInstant(value: String, timezone: TimeZone): Instant =
    LocalDate.parse(value).atStartOfDayIn(timezone)

fun dateStringToEndOfDayInstant(value: String, timezone: TimeZone): Instant =
    LocalDate.parse(value).plus(1, DateTimeUnit.DAY).atStartOfDayIn(timezone)

/**
 * Returns the current date in the system default time zone, equivalent to `java.time.LocalDate.now()`.
 */
fun todayInSystemTimeZone(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())
