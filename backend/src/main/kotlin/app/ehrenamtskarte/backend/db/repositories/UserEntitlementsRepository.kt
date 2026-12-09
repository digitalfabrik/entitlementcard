package app.ehrenamtskarte.backend.db.repositories

import app.ehrenamtskarte.backend.db.entities.UserEntitlements
import app.ehrenamtskarte.backend.db.entities.UserEntitlementsEntity
import kotlinx.datetime.LocalDate
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.time.Clock

object UserEntitlementsRepository {
    fun insert(userHash: ByteArray, startDate: LocalDate, endDate: LocalDate, revoked: Boolean, regionId: Int) {
        UserEntitlements.insert {
            it[UserEntitlements.userHash] = userHash
            it[UserEntitlements.startDate] = startDate
            it[UserEntitlements.endDate] = endDate
            it[UserEntitlements.revoked] = revoked
            it[UserEntitlements.regionId] = regionId
            it[lastUpdated] = Clock.System.now()
        }
    }

    fun update(userHash: ByteArray, startDate: LocalDate, endDate: LocalDate, revoked: Boolean, regionId: Int) {
        UserEntitlements.update({ UserEntitlements.userHash eq userHash }) {
            it[UserEntitlements.startDate] = startDate
            it[UserEntitlements.endDate] = endDate
            it[UserEntitlements.revoked] = revoked
            it[UserEntitlements.regionId] = regionId
            it[lastUpdated] = Clock.System.now()
        }
    }

    fun findByUserHash(userHash: ByteArray): UserEntitlementsEntity? =
        UserEntitlementsEntity.find {
            UserEntitlements.userHash eq userHash
        }.firstOrNull()
}
