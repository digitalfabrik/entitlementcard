package app.ehrenamtskarte.backend.projects

import app.ehrenamtskarte.backend.IntegrationTest
import app.ehrenamtskarte.backend.db.data.AppTheme00
import app.ehrenamtskarte.backend.db.data.Coordinates
import app.ehrenamtskarte.backend.db.data.MapConfig00
import app.ehrenamtskarte.backend.db.data.StoreCategories
import app.ehrenamtskarte.backend.db.entities.ProjectEntity
import app.ehrenamtskarte.backend.db.entities.ProjectState
import app.ehrenamtskarte.backend.db.entities.ProjectType
import app.ehrenamtskarte.backend.db.entities.ProjectVersionTextLabel
import app.ehrenamtskarte.backend.db.entities.ProjectVersionedTextEntity
import app.ehrenamtskarte.backend.db.entities.ProjectVersionedTexts
import app.ehrenamtskarte.backend.db.entities.Projects
import app.ehrenamtskarte.backend.db.entities.RegionEntity
import app.ehrenamtskarte.backend.db.entities.Regions
import app.ehrenamtskarte.backend.generated.CreateProject
import app.ehrenamtskarte.backend.generated.enums.ProjectTextLabel
import app.ehrenamtskarte.backend.generated.inputs.ProjectInput
import app.ehrenamtskarte.backend.graphql.shared.types.GraphQLExceptionCode
import app.ehrenamtskarte.backend.helper.ProjectInputBuilder
import app.ehrenamtskarte.backend.helper.TestAdministrators
import app.ehrenamtskarte.backend.helper.json
import app.ehrenamtskarte.backend.helper.toErrorObject
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inSubQuery
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.http.HttpStatus
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import app.ehrenamtskarte.backend.generated.enums.ProjectType as GraphQLProjectType

internal class CreateProjectTest : IntegrationTest() {
    private val projectCreator = TestAdministrators.PROJECT_CREATOR

    @AfterEach
    fun cleanUp() {
        transaction {
            val testProjectIds = Projects.select(Projects.id).where { Projects.label eq TEST_PROJECT_LABEL }
            ProjectVersionedTexts.deleteWhere { projectId inSubQuery testProjectIds }
            Regions.deleteWhere { projectId inSubQuery testProjectIds }
            Projects.deleteWhere { label eq TEST_PROJECT_LABEL }
        }
    }

    @Test
    fun `should return an error when the auth token is missing`() {
        val response = postGraphQL(createProjectMutation(ProjectInputBuilder.build()))

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(GraphQLExceptionCode.UNAUTHORIZED, response.toErrorObject().extensions.code)
    }

    @Test
    fun `should return an error when the user is not allowed to create projects`() {
        val response = postGraphQL(
            createProjectMutation(ProjectInputBuilder.build()),
            TestAdministrators.NUERNBERG_PROJECT_ADMIN.getJwtToken(),
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(GraphQLExceptionCode.FORBIDDEN, response.toErrorObject().extensions.code)
    }

    @Test
    fun `should return an error when the project label already exists`() {
        val response = postGraphQL(
            createProjectMutation(ProjectInputBuilder.build(label = "bayern.ehrenamtskarte.app")),
            projectCreator.getJwtToken(),
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(GraphQLExceptionCode.PROJECT_ALREADY_EXISTS, response.toErrorObject().extensions.code)
    }

    @Test
    fun `should return an error and create nothing when a store category does not exist`() {
        val response = postGraphQL(
            createProjectMutation(ProjectInputBuilder.build(storeCategoryIds = listOf(1, 999))),
            projectCreator.getJwtToken(),
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val error = response.toErrorObject()
        assertEquals(GraphQLExceptionCode.INVALID_INPUT, error.extensions.code)
        assertEquals("Unknown store categories passed", error.message)
        transaction {
            assertFalse(ProjectEntity.find { Projects.label eq TEST_PROJECT_LABEL }.any())
        }
    }

    @Test
    fun `should create the project with its region and texts`() {
        val response = postGraphQL(
            createProjectMutation(ProjectInputBuilder.build()),
            projectCreator.getJwtToken(),
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(true, response.json().findValue("result").asBoolean())

        transaction {
            val project = ProjectEntity.find { Projects.label eq TEST_PROJECT_LABEL }.single()

            assertEquals(ProjectType.Collective, project.type)
            assertEquals(ProjectState.Onboarding, project.state)
            assertEquals("https://test.sozialpass.app", project.adminUiBaseUrl)
            assertEquals("Europe/Berlin", project.adminTimeZoneDefault)
            assertEquals("https://download.sozialpass.app", project.appDownloadLink)
            assertEquals(MapConfig00(Coordinates(49.45, 11.08), 10.0), project.appMapConfig)
            val appTheme = assertIs<AppTheme00>(project.appTheme)
            assertEquals(0xFFD88C51.toInt(), appTheme.primaryLightColor)
            assertEquals(0xFFF9B787.toInt(), appTheme.primaryDarkColor)
            assertEquals(
                listOf(StoreCategories.Multimedia, StoreCategories.HealthSportsWellness),
                project.sharedStoreCategories,
            )

            val region = RegionEntity.find { Regions.projectId eq project.id }.single()

            assertEquals("Teststadt", region.name)
            assertEquals("Stadt", region.prefix)
            assertEquals("09564", region.regionIdentifier)
            assertEquals("https://www.teststadt.de", region.website)
            assertFalse(region.activatedForApplication)

            val texts = ProjectVersionedTextEntity.find { ProjectVersionedTexts.projectId eq project.id }.toList()

            assertEquals(ProjectVersionTextLabel.entries.toSet(), texts.map { it.label }.toSet())
            texts.forEach {
                assertEquals(1L, it.version)
                assertEquals(projectCreator.id, it.modifiedByAdministratorId.value)
            }
            assertEquals(
                "<p>DATA_PRIVACY_CONTENT</p>",
                texts.single { it.label == ProjectVersionTextLabel.DataPrivacyContent }.content,
            )
            assertEquals(
                "PROJECT_NAME",
                texts.single { it.label == ProjectVersionTextLabel.ProjectName }.content,
            )
        }
    }

    @Test
    fun `should create the project with the given project type`() {
        val response = postGraphQL(
            createProjectMutation(ProjectInputBuilder.build(type = GraphQLProjectType.INDIVIDUAL)),
            projectCreator.getJwtToken(),
        )

        assertEquals(HttpStatus.OK, response.statusCode)

        transaction {
            val project = ProjectEntity.find { Projects.label eq TEST_PROJECT_LABEL }.single()

            assertEquals(ProjectType.Individual, project.type)
        }
    }

    @ParameterizedTest
    @MethodSource("validationErrorTestCases")
    fun `should return a validation error when the project input is not valid`(testCase: ValidationErrorTestCase) {
        val response = postGraphQL(createProjectMutation(testCase.project), projectCreator.getJwtToken())

        assertEquals(HttpStatus.OK, response.statusCode)
        val error = response.toErrorObject()
        assertEquals(GraphQLExceptionCode.INVALID_INPUT, error.extensions.code)
        assertEquals(testCase.error, error.message)
    }

    private fun createProjectMutation(project: ProjectInput): CreateProject =
        CreateProject(CreateProject.Variables(project = project))

    data class ValidationErrorTestCase(
        val project: ProjectInput,
        val error: String,
    )

    companion object {
        private const val TEST_PROJECT_LABEL = "test.sozialpass.app"

        private val allTexts = ProjectInputBuilder.build().texts

        @JvmStatic
        fun validationErrorTestCases(): List<ValidationErrorTestCase> =
            listOf(
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(label = "Test Projekt"),
                    "Invalid project label: Test Projekt",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(label = "a".repeat(47) + ".app"),
                    "Invalid project label: ${"a".repeat(47)}.app",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(adminUiBaseUrl = "http://test.sozialpass.app"),
                    "Invalid https url passed for adminUiBaseUrl",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(appDownloadLink = "no url"),
                    "Invalid https url passed for appDownloadLink",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(adminTimeZoneDefault = "Europe/Nowhere"),
                    "Invalid time zone: Europe/Nowhere",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(latitude = 91.0),
                    "Invalid map coordinates",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(zoomLevel = 19.0),
                    "Invalid map zoom level: 19.0",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(primaryLightColor = 0x00D88C51),
                    "App theme colors must be opaque",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(primaryDarkColor = 0x80F9B787.toInt()),
                    "App theme colors must be opaque",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(storeCategoryIds = emptyList()),
                    "Store categories must be non-empty and unique",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(storeCategoryIds = listOf(1, 1)),
                    "Store categories must be non-empty and unique",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(regionName = " "),
                    "Invalid region name",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(regionIdentifier = "1234"),
                    "Invalid region identifier: 1234",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(regionWebsite = "www.teststadt.de"),
                    "Invalid https url passed for website",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(texts = allTexts.drop(1)),
                    "Missing texts: ${allTexts.first().label}",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(
                        texts = allTexts.map {
                            if (it.label == ProjectTextLabel.PROJECT_NAME) it.copy(content = "<b>Hof</b>") else it
                        },
                    ),
                    "HTML is not allowed for PROJECT_NAME",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(texts = allTexts + allTexts.first()),
                    "Texts must be unique per label",
                ),
                ValidationErrorTestCase(
                    ProjectInputBuilder.build(
                        texts = allTexts.drop(1) + allTexts.first().copy(content = " "),
                    ),
                    "Empty text passed for ${allTexts.first().label}",
                ),
            )
    }
}
