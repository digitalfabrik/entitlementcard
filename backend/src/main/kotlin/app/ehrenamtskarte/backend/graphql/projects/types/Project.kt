package app.ehrenamtskarte.backend.graphql.projects.types

import app.ehrenamtskarte.backend.db.entities.ProjectEntity

data class Project(
    val label: String,
    val type: ProjectType,
    val state: ProjectState,
    val adminUiBaseUrl: String?,
) {
    companion object {
        fun fromDbEntity(entity: ProjectEntity): Project =
            Project(
                label = entity.label,
                type = ProjectType.fromDbValue(entity.type),
                state = ProjectState.fromDbValue(entity.state),
                adminUiBaseUrl = entity.adminUiBaseUrl,
            )
    }
}
