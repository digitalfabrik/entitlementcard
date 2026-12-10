package app.ehrenamtskarte.backend.graphql.projects

import app.ehrenamtskarte.backend.db.data.AppTheme00
import app.ehrenamtskarte.backend.db.data.MapConfig00
import app.ehrenamtskarte.backend.db.entities.Categories
import app.ehrenamtskarte.backend.db.entities.ProjectEntity
import app.ehrenamtskarte.backend.db.entities.ProjectType
import app.ehrenamtskarte.backend.db.entities.ProjectVersionedTextEntity
import app.ehrenamtskarte.backend.db.entities.Projects
import app.ehrenamtskarte.backend.db.entities.RegionEntity
import app.ehrenamtskarte.backend.db.entities.mayCreateProject
import app.ehrenamtskarte.backend.graphql.auth.requireAuthContext
import app.ehrenamtskarte.backend.graphql.auth.requirePermission
import app.ehrenamtskarte.backend.graphql.exceptions.InvalidInputException
import app.ehrenamtskarte.backend.graphql.exceptions.ProjectAlreadyExistsException
import app.ehrenamtskarte.backend.graphql.projects.types.ProjectInput
import app.ehrenamtskarte.backend.graphql.projects.types.SUPPORTED_APP_LOCALES
import com.expediagroup.graphql.generator.annotations.GraphQLDescription
import graphql.schema.DataFetchingEnvironment
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.stereotype.Controller
import kotlin.time.Clock
import app.ehrenamtskarte.backend.db.data.Coordinates as DbCoordinates

private const val INITIAL_TEXT_VERSION = 1L

@Controller
class ProjectMutationController {
    @GraphQLDescription("Create a new collective project including its first region and texts")
    @MutationMapping
    fun createProject(
        @Argument project: ProjectInput,
        dfe: DataFetchingEnvironment,
    ): Boolean {
        val authContext = dfe.requireAuthContext()
        requirePermission(authContext.admin.mayCreateProject())
        project.validate()

        transaction {
            if (ProjectEntity.find { Projects.label eq project.label }.any()) {
                throw ProjectAlreadyExistsException()
            }
            val existingCategoryIds = Categories.select(Categories.id)
                .where { Categories.id inList project.storeCategoryIds }
                .map { it[Categories.id].value }
            if (existingCategoryIds.size != project.storeCategoryIds.size) {
                throw InvalidInputException("Unknown store categories passed")
            }

            val projectEntity = ProjectEntity.new {
                label = project.label
                type = ProjectType.Collective
                state = project.state.dbValue
                adminUiBaseUrl = project.adminUiBaseUrl
                adminTimeZoneDefault = project.adminTimeZoneDefault
                appDownloadLink = project.appDownloadLink
                appMapConfig = MapConfig00(
                    initialFocus = DbCoordinates(
                        latitude = project.mapConfig.initialFocus.lat,
                        longitude = project.mapConfig.initialFocus.lng,
                    ),
                    initialZoomLevel = project.mapConfig.initialZoomLevel,
                )
                appTheme = AppTheme00(
                    primaryLightColor = project.appTheme.primaryLightColor,
                    primaryDarkColor = project.appTheme.primaryDarkColor,
                )
                sharedAppLocales = SUPPORTED_APP_LOCALES.toTypedArray()
                sharedStoreCategories = project.storeCategoryIds
            }

            RegionEntity.new {
                projectId = projectEntity.id
                name = project.region.name
                prefix = project.region.prefix
                regionIdentifier = project.region.regionIdentifier
                website = project.region.website
                activatedForApplication = false
            }

            val now = Clock.System.now()
            project.texts.forEach { text ->
                ProjectVersionedTextEntity.new {
                    projectId = projectEntity.id
                    label = text.label.dbValue
                    version = INITIAL_TEXT_VERSION
                    modifiedAt = now
                    modifiedByAdministratorId = authContext.admin.id
                    // TODO 3276 Remove when the column language is dropped
                    language = "de"
                    content = text.content
                }
            }
        }
        return true
    }
}
