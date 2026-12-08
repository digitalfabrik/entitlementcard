package app.ehrenamtskarte.backend.graphql.projects.types

import app.ehrenamtskarte.backend.db.entities.ProjectEntity

data class Project(
    val project: String,
) {
    companion object {
        fun fromDbEntity(entity: ProjectEntity): Project = Project(project = entity.project)
    }
}
