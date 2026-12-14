package app.ehrenamtskarte.backend.graphql.projects.types

import app.ehrenamtskarte.backend.db.entities.ProjectEntity

data class Project(
    val label: String,
) {
    companion object {
        fun fromDbEntity(entity: ProjectEntity): Project = Project(label = entity.label)
    }
}
