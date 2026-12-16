package app.ehrenamtskarte.backend.projects

import app.ehrenamtskarte.backend.IntegrationTest
import app.ehrenamtskarte.backend.db.entities.ProjectEntity
import app.ehrenamtskarte.backend.db.entities.ProjectState
import app.ehrenamtskarte.backend.db.entities.ProjectType
import app.ehrenamtskarte.backend.db.entities.Projects
import app.ehrenamtskarte.backend.generated.GetProjects
import app.ehrenamtskarte.backend.generated.getprojects.Project
import app.ehrenamtskarte.backend.graphql.shared.types.GraphQLExceptionCode
import app.ehrenamtskarte.backend.helper.TestAdministrators
import app.ehrenamtskarte.backend.helper.toDataObject
import app.ehrenamtskarte.backend.helper.toErrorObject
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import kotlin.test.assertEquals
import app.ehrenamtskarte.backend.generated.enums.ProjectState as GraphQLProjectState
import app.ehrenamtskarte.backend.generated.enums.ProjectType as GraphQLProjectType

internal class GetProjectsTest : IntegrationTest() {
    @AfterEach
    fun cleanUp() {
        transaction {
            Projects.deleteWhere { label eq TEST_PROJECT_LABEL }
        }
    }

    @Test
    fun `should return an error when the auth token is missing`() {
        val response = postGraphQL(GetProjects())

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(GraphQLExceptionCode.UNAUTHORIZED, response.toErrorObject().extensions.code)
    }

    @Test
    fun `should return an error when the user is not allowed to view all projects`() {
        val response = postGraphQL(GetProjects(), TestAdministrators.NUERNBERG_PROJECT_ADMIN.getJwtToken())

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(GraphQLExceptionCode.FORBIDDEN, response.toErrorObject().extensions.code)
    }

    @Test
    fun `should return all projects sorted by label`() {
        transaction {
            ProjectEntity.new {
                label = TEST_PROJECT_LABEL
                type = ProjectType.Collective
                state = ProjectState.Onboarding
                adminUiBaseUrl = "https://test.sozialpass.app"
            }
        }

        val response = postGraphQL(GetProjects(), TestAdministrators.PROJECT_CREATOR.getJwtToken())

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(
            listOf(
                Project(
                    label = "bayern.ehrenamtskarte.app",
                    type = GraphQLProjectType.INDIVIDUAL,
                    state = GraphQLProjectState.ACTIVE,
                    adminUiBaseUrl = null,
                ),
                Project(
                    label = "koblenz.sozialpass.app",
                    type = GraphQLProjectType.INDIVIDUAL,
                    state = GraphQLProjectState.ACTIVE,
                    adminUiBaseUrl = null,
                ),
                Project(
                    label = "nuernberg.sozialpass.app",
                    type = GraphQLProjectType.INDIVIDUAL,
                    state = GraphQLProjectState.ACTIVE,
                    adminUiBaseUrl = null,
                ),
                Project(
                    label = TEST_PROJECT_LABEL,
                    type = GraphQLProjectType.COLLECTIVE,
                    state = GraphQLProjectState.ONBOARDING,
                    adminUiBaseUrl = "https://test.sozialpass.app",
                ),
            ),
            response.toDataObject<List<Project>>(),
        )
    }

    companion object {
        private const val TEST_PROJECT_LABEL = "test.sozialpass.app"
    }
}
