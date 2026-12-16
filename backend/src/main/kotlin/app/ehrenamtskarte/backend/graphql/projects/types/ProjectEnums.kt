package app.ehrenamtskarte.backend.graphql.projects.types

import app.ehrenamtskarte.backend.db.entities.ProjectVersionTextLabel
import app.ehrenamtskarte.backend.db.entities.ProjectState as DbProjectState
import app.ehrenamtskarte.backend.db.entities.ProjectType as DbProjectType

enum class ProjectState(val dbValue: DbProjectState) {
    ONBOARDING(DbProjectState.Onboarding),
    ACTIVE(DbProjectState.Active),
    OFFBOARDING(DbProjectState.Offboarding),
    ;

    companion object {
        fun fromDbValue(dbValue: DbProjectState): ProjectState = entries.single { it.dbValue == dbValue }
    }
}

enum class ProjectType(val dbValue: DbProjectType) {
    INDIVIDUAL(DbProjectType.Individual),
    COLLECTIVE(DbProjectType.Collective),
    ;

    companion object {
        fun fromDbValue(dbValue: DbProjectType): ProjectType = entries.single { it.dbValue == dbValue }
    }
}

enum class ProjectTextLabel(val dbValue: ProjectVersionTextLabel) {
    DATA_PRIVACY_HEADLINE(ProjectVersionTextLabel.DataPrivacyHeadline),
    DATA_PRIVACY_CONTENT(ProjectVersionTextLabel.DataPrivacyContent),
    DISCLAIMER_CONTENT(ProjectVersionTextLabel.DisclaimerContent),
    PROJECT_NAME(ProjectVersionTextLabel.ProjectName),
    PUBLISHER_ADDRESS(ProjectVersionTextLabel.PublisherAddress),
    PUBLISHER_TEXT(ProjectVersionTextLabel.PublisherText),
    SENDER_SIGNATURE(ProjectVersionTextLabel.SenderSignature),
}
