package app.ehrenamtskarte.backend.helper

import app.ehrenamtskarte.backend.generated.enums.ProjectState
import app.ehrenamtskarte.backend.generated.enums.ProjectTextLabel
import app.ehrenamtskarte.backend.generated.enums.ProjectType
import app.ehrenamtskarte.backend.generated.inputs.AppThemeInput
import app.ehrenamtskarte.backend.generated.inputs.CoordinatesInput
import app.ehrenamtskarte.backend.generated.inputs.MapConfigInput
import app.ehrenamtskarte.backend.generated.inputs.ProjectInput
import app.ehrenamtskarte.backend.generated.inputs.ProjectRegionInput
import app.ehrenamtskarte.backend.generated.inputs.ProjectTextInput

object ProjectInputBuilder {
    private val plainTextLabels = setOf(
        ProjectTextLabel.DATA_PRIVACY_HEADLINE,
        ProjectTextLabel.PROJECT_NAME,
    )

    fun build(
        label: String = "test.sozialpass.app",
        type: ProjectType = ProjectType.COLLECTIVE,
        adminUiBaseUrl: String = "https://test.sozialpass.app",
        adminTimeZoneDefault: String = "Europe/Berlin",
        appDownloadLink: String = "https://download.sozialpass.app",
        latitude: Double = 49.45,
        longitude: Double = 11.08,
        zoomLevel: Double = 10.0,
        primaryLightColor: Int = 0xFFD88C51.toInt(),
        primaryDarkColor: Int = 0xFFF9B787.toInt(),
        storeCategoryIds: List<Int> = listOf(1, 2),
        regionName: String = "Teststadt",
        regionPrefix: String = "Stadt",
        regionIdentifier: String = "09564",
        regionWebsite: String = "https://www.teststadt.de",
        texts: List<ProjectTextInput> = ProjectTextLabel.entries
            .filter { it != ProjectTextLabel.__UNKNOWN_VALUE }
            .map { ProjectTextInput(label = it, content = if (it in plainTextLabels) "$it" else "<p>$it</p>") },
    ) = ProjectInput(
        label = label,
        type = type,
        state = ProjectState.ONBOARDING,
        adminUiBaseUrl = adminUiBaseUrl,
        adminTimeZoneDefault = adminTimeZoneDefault,
        appDownloadLink = appDownloadLink,
        mapConfig = MapConfigInput(
            initialFocus = CoordinatesInput(lat = latitude, lng = longitude),
            initialZoomLevel = zoomLevel,
        ),
        appTheme = AppThemeInput(primaryLightColor = primaryLightColor, primaryDarkColor = primaryDarkColor),
        storeCategoryIds = storeCategoryIds,
        region = ProjectRegionInput(
            name = regionName,
            prefix = regionPrefix,
            regionIdentifier = regionIdentifier,
            website = regionWebsite,
        ),
        texts = texts,
    )
}
