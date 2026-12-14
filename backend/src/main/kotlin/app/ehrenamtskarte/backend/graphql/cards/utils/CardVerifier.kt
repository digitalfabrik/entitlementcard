package app.ehrenamtskarte.backend.graphql.cards.utils

import app.ehrenamtskarte.backend.db.entities.CardEntity
import app.ehrenamtskarte.backend.db.entities.UserEntitlementsEntity
import app.ehrenamtskarte.backend.db.repositories.CardRepository
import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import javax.crypto.spec.SecretKeySpec
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.toJavaDuration
import kotlin.time.toJavaInstant

val TIME_STEP: Duration = 30.seconds
const val TOTP_LENGTH = 6

private val EPOCH_DAY_ZERO = LocalDate(1970, 1, 1)

object CardVerifier {
    fun verifyStaticCard(cardEntity: CardEntity, timezone: TimeZone): Boolean =
        !isExpired(cardEntity.expirationDay, timezone) &&
            isYetValid(cardEntity.startDay, timezone) &&
            !cardEntity.revoked

    fun verifyDynamicCard(cardEntity: CardEntity, totp: Int, timezone: TimeZone): Boolean =
        !isExpired(cardEntity.expirationDay, timezone) &&
            isYetValid(cardEntity.startDay, timezone) &&
            !cardEntity.revoked &&
            isTotpValid(totp, cardEntity.totpSecret)

    fun isExpired(expirationDay: Long?, timezone: TimeZone): Boolean =
        expirationDay != null && !isOnOrBeforeToday(daysSinceEpochToDate(expirationDay), timezone)

    // TODO Remove transaction
    fun isExtendable(project: String, cardHash: ByteArray): Boolean {
        val card = transaction { CardRepository.findByHash(project, cardHash) } ?: return false
        val expirationDay = card.expirationDay ?: return false
        val entitlementId = card.entitlementId ?: return false
        val userEntitlement = transaction { UserEntitlementsEntity.findById(entitlementId) } ?: return false

        return LocalDate.fromEpochDays(expirationDay) < userEntitlement.endDate
    }

    private fun isYetValid(startDay: Long?, timezone: TimeZone): Boolean =
        startDay === null || isOnOrAfterToday(daysSinceEpochToDate(startDay), timezone)

    private fun isTotpValid(totp: Int, secret: ByteArray?): Boolean =
        when {
            secret == null -> false
            generateTotp(secret) == totp -> true
            // current TOTP is invalid, but we are also happy with the previous/next one
            // This means, we tolerate that the device time is shifted by 30s from the server time.
            generateTotp(secret, Clock.System.now() - TIME_STEP) == totp -> true
            generateTotp(secret, Clock.System.now() + TIME_STEP) == totp -> true
            else -> false
        }

    private fun generateTotp(secret: ByteArray, timestamp: Instant = Clock.System.now()): Int =
        TimeBasedOneTimePasswordGenerator(
            TIME_STEP.toJavaDuration(),
            TOTP_LENGTH,
            TimeBasedOneTimePasswordGenerator.TOTP_ALGORITHM_HMAC_SHA256,
        ).let {
            it.generateOneTimePassword(SecretKeySpec(secret, it.algorithm), timestamp.toJavaInstant())
        }
}

fun daysSinceEpochToDate(days: Long): LocalDate = LocalDate.fromEpochDays(days)

fun isOnOrBeforeToday(maxInclusiveDay: LocalDate, timezone: TimeZone, clock: Clock = Clock.System): Boolean {
    // Cards issues for day == 0 are never valid!
    return if (maxInclusiveDay == EPOCH_DAY_ZERO) {
        false
    } else {
        // not after includes the current day
        clock.todayIn(timezone) <= maxInclusiveDay
    }
}

fun isOnOrAfterToday(maxInclusiveDay: LocalDate, timezone: TimeZone, clock: Clock = Clock.System): Boolean {
    // Cards issues for day == 0 are never valid!
    return if (maxInclusiveDay == EPOCH_DAY_ZERO) {
        false
    } else {
        // not before includes the current day
        clock.todayIn(timezone) >= maxInclusiveDay
    }
}
