package app.ehrenamtskarte.backend.db.entities

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

object Projects : IntIdTable() {
    /**
     * Generic short identifier, like `bayern.ehrenamtskarte.app` (renamed to label to not clash with `id`)
     *
     * Originally from:
     *   - from `backend:Project.project`
     *   - from `backend:ProjectConfig.id`
     *   - from `administration:ProjectConfig`
     *
     * TODO Should we lift or raise the length limit here?
     */
    val label = varchar("label", 50).uniqueIndex()
}

class ProjectEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<ProjectEntity>(Projects)

    var label by Projects.label
}
