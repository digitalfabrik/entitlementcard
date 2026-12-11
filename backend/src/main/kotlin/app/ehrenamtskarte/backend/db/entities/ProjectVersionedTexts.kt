package app.ehrenamtskarte.backend.db.entities

import app.ehrenamtskarte.backend.db.columns.EnumerationWithDbValue
import app.ehrenamtskarte.backend.db.columns.enumerationByValue
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.dao.LongEntity
import org.jetbrains.exposed.v1.dao.LongEntityClass
import org.jetbrains.exposed.v1.datetime.timestamp

enum class ProjectVersionTextLabel(override val dbValue: String) : EnumerationWithDbValue {
    /**
     * The data privacy text headline
     * Originally: `build-configs:ProjectConfig.dataPrivacyHeadline
     */
    DataPrivacyHeadline("data_privacy.headline"),

    /**
     * The data privacy text content
     * Originally: `build-configs:ProjectConfig.dataPrivacyContent
     */
    DataPrivacyContent("data_privacy.content"),

    /**
     * The legal disclaimer text
     * Originally: `build-configs:ProjectConfig.disclaimerText`
     */
    DisclaimerContent("disclaimer.content"),

    /**
     * A concise project name for displaying
     * Originally: [app.ehrenamtskarte.backend.config.ProjectConfig.administrationName]
     */
    ProjectName("project.name"),

    /**
     * The publisher's address
     * Originally: `build-configs:CommonBuildCOnfigType.publisherAddress`
     */
    PublisherAddress("publisher.address"),

    /**
     * The publisher's address
     * Originally: `build-configs:CommonBuildCOnfigType.publisherText`
     */
    PublisherText("publisher.text"),

    /**
     * Generic sender name for messages/emails
     * Originally [app.ehrenamtskarte.backend.config.ProjectConfig.administrationName].
     */
    SenderName("sender.name"),

    /**
     * Generic sender signature for messages/emails
     * Originally: [app.ehrenamtskarte.backend.config.ProjectConfig.emailSignature]
     */
    SenderSignature("sender.signature"),
}

object ProjectVersionedTexts : LongIdTable("projectversionedtexts") {
    var projectId = reference("projectId", Projects)
    var label = enumerationByValue<ProjectVersionTextLabel>("label")
    var version = long("version")

    var modifiedAt = timestamp("modifiedAt")
    var modifiedByAdministratorId = reference("modifiedByAdministratorId", Administrators)

    /** ISO 639-1 language code or null, if this is the default version */
    var language = varchar("language", 2).nullable()
    var content = text("content")

    init {
        uniqueIndex("projectversionedtexts__uidx", projectId, label, version, language)
    }
}

class ProjectVersionedTextEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object : LongEntityClass<ProjectVersionedTextEntity>(ProjectVersionedTexts)

    var projectId by ProjectVersionedTexts.projectId
    var label by ProjectVersionedTexts.label
    var version by ProjectVersionedTexts.version

    var modifiedAt by ProjectVersionedTexts.modifiedAt
    var modifiedByAdministratorId by ProjectVersionedTexts.modifiedByAdministratorId

    var language by ProjectVersionedTexts.language
    var content by ProjectVersionedTexts.content
}
