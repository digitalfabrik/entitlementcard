package app.ehrenamtskarte.backend.db.entities

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.ULongIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.datetime.timestamp

object TranslatedVersionedText : ULongIdTable("translatedVersionedText") {
    var label = varchar("label", 255)
    var version = uinteger("version")
    var modifiedAt = timestamp("modifiedAt")
    var modifiedByAdministratorId = reference("modifiedByAdministratorId", Administrators)

    /** ISO 639-1 language code */
    var language = varchar("language", 2)
    var content = text("content")
}

class TranslatedTextEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<ProjectEntity>(Projects)

    var label by TranslatedVersionedText.label
    var version by TranslatedVersionedText.version

    var modifiedAt by TranslatedVersionedText.modifiedAt
    var modifiedByAdministratorId by TranslatedVersionedText.modifiedByAdministratorId

    var language by TranslatedVersionedText.language
    var content by TranslatedVersionedText.content
}
