package app.ehrenamtskarte.backend.graphql.auth

import app.ehrenamtskarte.backend.config.BackendConfiguration
import app.ehrenamtskarte.backend.db.entities.AdministratorEntity
import app.ehrenamtskarte.backend.db.entities.ProjectEntity
import app.ehrenamtskarte.backend.db.entities.Projects
import app.ehrenamtskarte.backend.db.entities.mayCreateUser
import app.ehrenamtskarte.backend.db.entities.mayDeleteUser
import app.ehrenamtskarte.backend.db.entities.mayEditUser
import app.ehrenamtskarte.backend.db.repositories.AdministratorsRepository
import app.ehrenamtskarte.backend.db.repositories.RegionsRepository
import app.ehrenamtskarte.backend.graphql.auth.types.Role
import app.ehrenamtskarte.backend.graphql.exceptions.EmailAlreadyExistsException
import app.ehrenamtskarte.backend.graphql.exceptions.RegionNotFoundException
import app.ehrenamtskarte.backend.shared.exceptions.ForbiddenException
import app.ehrenamtskarte.backend.shared.exceptions.ProjectNotFoundException
import app.ehrenamtskarte.backend.shared.exceptions.UnauthorizedException
import app.ehrenamtskarte.backend.shared.mail.Mailer
import com.expediagroup.graphql.generator.annotations.GraphQLDescription
import graphql.schema.DataFetchingEnvironment
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.stereotype.Controller

@Controller
class ManageUsersMutationController(
    private val backendConfig: BackendConfiguration,
    private val mailerService: Mailer,
) {
    @GraphQLDescription(
        "Creates a new administrator. " +
            "The projectLabel defaults to the project of the requesting administrator. " +
            "Only administrators without a project (PROJECT_CREATOR) have to pass it.",
    )
    @MutationMapping
    fun createAdministrator(
        @Argument email: String,
        @Argument role: Role,
        @Argument regionId: Int?,
        @Argument sendWelcomeMail: Boolean,
        @Argument projectLabel: String?,
        dfe: DataFetchingEnvironment,
    ): Boolean {
        val authContext = dfe.requireAuthContext()
        val targetProject = projectLabel ?: authContext.project

        transaction {
            val targetProjectEntity = ProjectEntity.find { Projects.label eq targetProject }.firstOrNull()
                ?: throw ProjectNotFoundException(targetProject)
            val region = regionId?.let {
                RegionsRepository.findByIdInProject(targetProject, it) ?: throw RegionNotFoundException()
            }

            if (!authContext.admin.mayCreateUser(targetProjectEntity.id.value, role, region)) {
                throw ForbiddenException()
            }
            val projectConfig = backendConfig.getProjectConfig(targetProject)

            if (AdministratorsRepository.emailAlreadyExists(email)) {
                throw EmailAlreadyExistsException()
            }

            val newUser = AdministratorsRepository.insert(targetProject, email, null, role, regionId)

            if (sendWelcomeMail) {
                val key = AdministratorsRepository.setNewPasswordResetKey(newUser)
                mailerService.sendWelcomeMail(
                    projectConfig,
                    key,
                    email,
                )
            }
        }
        return true
    }

    @GraphQLDescription("Edits an existing administrator")
    @MutationMapping
    fun editAdministrator(
        @Argument adminId: Int,
        @Argument newEmail: String,
        @Argument newRole: Role,
        @Argument newRegionId: Int?,
        dfe: DataFetchingEnvironment,
    ): Boolean {
        val authContext = dfe.requireAuthContext()

        transaction {
            val adminToEdit = AdministratorEntity.findById(adminId) ?: throw UnauthorizedException()

            val adminToEditProject = adminToEdit.project ?: throw ForbiddenException()
            val newRegion = newRegionId?.let { RegionsRepository.findByIdInProject(adminToEditProject.label, it) }

            if (!authContext.admin.mayEditUser(adminToEdit, adminToEditProject.id.value, newRole, newRegion)) {
                throw ForbiddenException()
            }

            if (newEmail != adminToEdit.email && AdministratorsRepository.emailAlreadyExists(newEmail)) {
                throw EmailAlreadyExistsException()
            }

            adminToEdit.email = newEmail
            adminToEdit.role = newRole.db_value
            adminToEdit.regionId = newRegion?.id
        }
        return true
    }

    @GraphQLDescription("Deletes an existing administrator")
    @MutationMapping
    fun deleteAdministrator(
        @Argument adminId: Int,
        dfe: DataFetchingEnvironment,
    ): Boolean {
        val authContext = dfe.requireAuthContext()

        transaction {
            val adminToDelete = AdministratorEntity.findById(adminId) ?: throw UnauthorizedException()

            if (!authContext.admin.mayDeleteUser(adminToDelete)) {
                throw ForbiddenException()
            }

            AdministratorsRepository.deleteAdministrator(adminToDelete)
        }
        return true
    }
}
