package app.ehrenamtskarte.backend.graphql.projects

import app.ehrenamtskarte.backend.db.entities.ProjectEntity
import app.ehrenamtskarte.backend.db.entities.Projects
import app.ehrenamtskarte.backend.graphql.BaseDataLoader
import app.ehrenamtskarte.backend.graphql.projects.types.Project
import org.jetbrains.exposed.v1.core.inList
import org.springframework.stereotype.Component

@Component
class ProjectDataLoader : BaseDataLoader<Int, Project>() {
    override fun loadBatch(keys: List<Int>): Map<Int, Project> =
        ProjectEntity.find { Projects.id inList keys }
            .associate { it.id.value to Project.fromDbEntity(it) }
}
