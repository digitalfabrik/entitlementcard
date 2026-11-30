package app.ehrenamtskarte.backend.graphql.auth

import app.ehrenamtskarte.backend.db.entities.AdministratorEntity
import app.ehrenamtskarte.backend.db.entities.Administrators
import app.ehrenamtskarte.backend.db.entities.ProjectEntity
import app.ehrenamtskarte.backend.db.entities.Projects
import app.ehrenamtskarte.backend.shared.exceptions.ForbiddenException
import app.ehrenamtskarte.backend.shared.exceptions.UnauthorizedException
import com.expediagroup.graphql.generator.extensions.get
import graphql.schema.DataFetchingEnvironment
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

data class AuthContext(
    val admin: AdministratorEntity,
    private val projectEntityOrNull: ProjectEntity?,
) {
    val adminId: Int
        get() = admin.id.value

    val projectEntity: ProjectEntity
        get() = projectEntityOrNull ?: throw ForbiddenException()

    val projectId: Int
        get() = projectEntity.id.value

    val project: String
        get() = projectEntity.project

    val projectEntityId: EntityID<Int>
        get() = projectEntity.id

    companion object {
        /**
         * Creates an AuthContext from a given JWT payload by fetching
         * the administrator and, if present, the project details from the database.
         * Returns null if the administrator is not found.
         */
        fun fromJwtPayload(payload: JwtPayload): AuthContext? =
            transaction {
                (Administrators leftJoin Projects)
                    .select(Administrators.columns + Projects.columns)
                    .where { Administrators.id eq payload.adminId }
                    .singleOrNull()
                    ?.let { row ->
                        AuthContext(
                            admin = AdministratorEntity.wrapRow(row),
                            projectEntityOrNull = row[Administrators.projectId]?.let { ProjectEntity.wrapRow(row) },
                        )
                    }
            }
    }
}

fun DataFetchingEnvironment.requireAuthContext(): AuthContext =
    graphQlContext.get<AuthContext>() ?: throw UnauthorizedException()
