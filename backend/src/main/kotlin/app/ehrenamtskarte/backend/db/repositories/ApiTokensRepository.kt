package app.ehrenamtskarte.backend.db.repositories

import app.ehrenamtskarte.backend.db.entities.ApiTokenEntity
import app.ehrenamtskarte.backend.db.entities.ApiTokenType
import app.ehrenamtskarte.backend.db.entities.ApiTokens
import kotlinx.datetime.LocalDate
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq

object ApiTokensRepository {
    fun insert(
        tokenHash: ByteArray,
        adminId: EntityID<Int>,
        expirationDate: LocalDate,
        projectId: EntityID<Int>,
        type: ApiTokenType,
    ): ApiTokenEntity =
        ApiTokenEntity.Companion.new {
            this.tokenHash = tokenHash
            this.creator = adminId
            this.expirationDate = expirationDate
            this.projectId = projectId
            this.type = type
        }

    fun findByTokenHash(tokenHash: ByteArray): ApiTokenEntity? =
        ApiTokenEntity.Companion.find {
            (ApiTokens.tokenHash eq tokenHash)
        }.singleOrNull()
}
