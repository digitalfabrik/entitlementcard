package app.ehrenamtskarte.backend.graphql.projects

import app.ehrenamtskarte.backend.db.entities.ProjectEntity
import app.ehrenamtskarte.backend.db.entities.Projects
import app.ehrenamtskarte.backend.db.entities.mayViewAllProjects
import app.ehrenamtskarte.backend.graphql.auth.requireAuthContext
import app.ehrenamtskarte.backend.graphql.projects.types.Project
import app.ehrenamtskarte.backend.shared.exceptions.ForbiddenException
import com.expediagroup.graphql.generator.annotations.GraphQLDescription
import graphql.schema.DataFetchingEnvironment
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller

@Controller
class ProjectQueryController {
    @GraphQLDescription("Returns all projects. This query requires the role PROJECT_CREATOR.")
    @QueryMapping
    fun getProjects(dfe: DataFetchingEnvironment): List<Project> {
        val authContext = dfe.requireAuthContext()

        return transaction {
            if (!authContext.admin.mayViewAllProjects()) {
                throw ForbiddenException()
            }
            ProjectEntity.all()
                .orderBy(Projects.project to SortOrder.ASC)
                .map { Project.fromDbEntity(it) }
        }
    }
}
