package app.ehrenamtskarte.backend.graphql.auth

import app.ehrenamtskarte.backend.db.entities.Administrators
import app.ehrenamtskarte.backend.db.entities.ApiTokenType
import app.ehrenamtskarte.backend.db.entities.ApiTokens
import app.ehrenamtskarte.backend.db.entities.TOKEN_LENGTH
import app.ehrenamtskarte.backend.db.entities.mayAddApiTokensInProject
import app.ehrenamtskarte.backend.db.entities.mayDeleteApiTokensInProject
import app.ehrenamtskarte.backend.db.entities.mayViewApiMetadataInProject
import app.ehrenamtskarte.backend.db.repositories.ApiTokensRepository
import app.ehrenamtskarte.backend.graphql.auth.types.ApiTokenMetaData
import app.ehrenamtskarte.backend.graphql.auth.types.Role
import app.ehrenamtskarte.backend.shared.crypto.PasswordCrypto
import app.ehrenamtskarte.backend.shared.exceptions.ForbiddenException
import app.ehrenamtskarte.backend.shared.utils.todayInSystemTimeZone
import com.expediagroup.graphql.generator.annotations.GraphQLDescription
import graphql.schema.DataFetchingEnvironment
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller
import java.security.SecureRandom
import java.util.Base64

fun getByteArrayLength() = 3 * TOKEN_LENGTH / 4 // 4*(n/3) chars are needed to represent n bytes

@Controller
class ApiTokenController {
    @GraphQLDescription("Creates a new api token for user import endpoint")
    @MutationMapping
    fun createApiToken(
        @Argument expiresIn: Int,
        dfe: DataFetchingEnvironment,
    ): String {
        val authContext = dfe.requireAuthContext()

        val admin = authContext.admin.takeIf { it.mayAddApiTokensInProject() }
            ?: throw ForbiddenException()

        val type = if (admin.role == Role.PROJECT_ADMIN.db_value) {
            ApiTokenType.USER_IMPORT
        } else {
            ApiTokenType.VERIFIED_APPLICATION
        }

        val bytes = ByteArray(getByteArrayLength())
        SecureRandom().nextBytes(bytes)
        val token = Base64.getEncoder().encodeToString(bytes)

        val tokenHash = PasswordCrypto.hashWithSHA256(token.toByteArray())
        val expirationDate = todayInSystemTimeZone().plus(expiresIn, DateTimeUnit.MONTH)

        transaction {
            ApiTokensRepository.insert(tokenHash, admin.id, expirationDate, authContext.projectEntityId, type)
        }

        return token
    }

    @GraphQLDescription("Deletes a selected API token")
    @MutationMapping
    fun deleteApiToken(
        @Argument id: Int,
        dfe: DataFetchingEnvironment,
    ): Int {
        val authContext = dfe.requireAuthContext()
        val admin = authContext.admin.takeIf { it.mayDeleteApiTokensInProject() }
            ?: throw ForbiddenException()

        transaction {
            if (admin.role == Role.PROJECT_ADMIN.db_value) {
                ApiTokens.deleteWhere {
                    (ApiTokens.id eq id) and (projectId eq authContext.projectEntityId)
                }
            }
            if (admin.role == Role.EXTERNAL_VERIFIED_API_USER.db_value) {
                ApiTokens.deleteWhere {
                    (ApiTokens.id eq id) and (projectId eq authContext.projectEntityId) and
                        (type eq ApiTokenType.VERIFIED_APPLICATION)
                }
            }
        }

        return id
    }
}

@Controller
class ApiTokenQueryController {
    @GraphQLDescription("Gets metadata of all api tokens for a project")
    @QueryMapping
    fun getApiTokenMetaData(dfe: DataFetchingEnvironment): List<ApiTokenMetaData> {
        val authContext = dfe.requireAuthContext()
        val admin = authContext.admin.takeIf { it.mayViewApiMetadataInProject() }
            ?: throw ForbiddenException()

        return transaction {
            (ApiTokens leftJoin Administrators)
                .select(ApiTokens.columns + Administrators.email)
                .where {
                    when (admin.role) {
                        Role.EXTERNAL_VERIFIED_API_USER.db_value -> (Administrators.email eq admin.email) and
                            (ApiTokens.type eq ApiTokenType.VERIFIED_APPLICATION)
                        Role.PROJECT_ADMIN.db_value -> ApiTokens.projectId eq authContext.projectEntityId
                        else -> Op.FALSE
                    }
                }
                .map {
                    ApiTokenMetaData(
                        it[ApiTokens.id].value,
                        it[Administrators.email],
                        it[ApiTokens.expirationDate].toString(),
                        it[ApiTokens.type],
                    )
                }
        }
    }
}
