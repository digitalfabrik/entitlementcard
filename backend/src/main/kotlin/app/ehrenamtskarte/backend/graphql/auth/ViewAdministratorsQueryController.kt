package app.ehrenamtskarte.backend.graphql.auth

import app.ehrenamtskarte.backend.db.entities.AdministratorEntity
import app.ehrenamtskarte.backend.db.entities.Administrators
import app.ehrenamtskarte.backend.db.entities.Projects
import app.ehrenamtskarte.backend.db.entities.RegionEntity
import app.ehrenamtskarte.backend.db.entities.Regions
import app.ehrenamtskarte.backend.db.entities.mayViewProjectAdminsOfAllProjects
import app.ehrenamtskarte.backend.db.entities.mayViewUsersInProject
import app.ehrenamtskarte.backend.db.entities.mayViewUsersInRegion
import app.ehrenamtskarte.backend.graphql.auth.types.Administrator
import app.ehrenamtskarte.backend.graphql.auth.types.Role
import app.ehrenamtskarte.backend.graphql.exceptions.RegionNotFoundException
import app.ehrenamtskarte.backend.shared.exceptions.ForbiddenException
import app.ehrenamtskarte.backend.shared.exceptions.UnauthorizedException
import com.expediagroup.graphql.generator.annotations.GraphQLDescription
import graphql.schema.DataFetchingEnvironment
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.not
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller

@Controller
class ViewAdministratorsQueryController {
    @GraphQLDescription("Returns the requesting administrator as retrieved from his JWT token.")
    @QueryMapping
    fun whoAmI(dfe: DataFetchingEnvironment): Administrator {
        val admin = dfe.requireAuthContext().admin

        return transaction {
            if (admin.deleted) {
                throw UnauthorizedException()
            }
            Administrator.fromDbEntity(admin)
        }
    }

    @GraphQLDescription(
        "Returns all administrators in a project. This query requires the role PROJECT_ADMIN.",
    )
    @QueryMapping
    fun getUsersInProject(dfe: DataFetchingEnvironment): List<Administrator> {
        val authContext = dfe.requireAuthContext()

        return transaction {
            if (!authContext.admin.mayViewUsersInProject(authContext.projectId)) {
                throw ForbiddenException()
            }
            (Administrators leftJoin Regions)
                .select(Administrators.columns)
                .where(Administrators.projectId eq authContext.projectId and not(Administrators.deleted))
                .orderBy(Regions.name to SortOrder.ASC, Administrators.email to SortOrder.ASC)
                .map { Administrator.fromDbEntity(AdministratorEntity.wrapRow(it)) }
        }
    }

    @GraphQLDescription(
        "Returns the project admins of all projects. This query requires the role PROJECT_CREATOR.",
    )
    @QueryMapping
    fun getProjectAdmins(dfe: DataFetchingEnvironment): List<Administrator> {
        val authContext = dfe.requireAuthContext()

        return transaction {
            if (!authContext.admin.mayViewProjectAdminsOfAllProjects()) {
                throw ForbiddenException()
            }
            (Administrators innerJoin Projects)
                .select(Administrators.columns)
                .where(Administrators.role eq Role.PROJECT_ADMIN.db_value and not(Administrators.deleted))
                .orderBy(Projects.project to SortOrder.ASC, Administrators.email to SortOrder.ASC)
                .map { Administrator.fromDbEntity(AdministratorEntity.wrapRow(it)) }
        }
    }

    @GraphQLDescription(
        "Returns all administrators in a region. This query requires the role REGION_ADMIN or PROJECT_ADMIN.",
    )
    @QueryMapping
    fun getUsersInRegion(
        @Argument regionId: Int,
        dfe: DataFetchingEnvironment,
    ): List<Administrator> {
        val authContext = dfe.requireAuthContext()

        return transaction {
            val region = RegionEntity.findById(regionId) ?: throw RegionNotFoundException()
            if (!authContext.admin.mayViewUsersInRegion(region)) {
                throw ForbiddenException()
            }
            AdministratorEntity
                .find { Administrators.regionId eq regionId and not(Administrators.deleted) }
                .orderBy(Administrators.email to SortOrder.ASC)
                .map { Administrator.fromDbEntity(it) }
        }
    }
}
