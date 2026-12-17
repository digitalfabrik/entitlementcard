package app.ehrenamtskarte.backend.graphql.projects.types

import app.ehrenamtskarte.backend.graphql.exceptions.InvalidInputException
import app.ehrenamtskarte.backend.graphql.stores.types.Coordinates
import java.net.URI
import java.time.DateTimeException
import java.time.ZoneId

private const val PROJECT_LABEL_MAX_LENGTH = 50
private const val REGION_NAME_MAX_LENGTH = 100
private const val REGION_PREFIX_MAX_LENGTH = 30
private const val REGION_WEBSITE_MAX_LENGTH = 400

private val LATITUDE_RANGE = -90.0..90.0
private val LONGITUDE_RANGE = -180.0..180.0
private val ZOOM_LEVEL_RANGE = 4.0..18.0

private val PROJECT_LABEL_REGEX = Regex("^[a-z0-9]+(-[a-z0-9]+)*(\\.[a-z0-9]+(-[a-z0-9]+)*)+$")
private val REGION_IDENTIFIER_REGEX = Regex("^\\d{5}$")

data class ProjectInput(
    val label: String,
    val type: ProjectType,
    val state: ProjectState,
    val adminUiBaseUrl: String,
    val adminTimeZoneDefault: String,
    val appDownloadLink: String,
    val mapConfig: MapConfigInput,
    val appTheme: AppThemeInput,
    val storeCategoryIds: List<Int>,
    val region: ProjectRegionInput,
    val texts: List<ProjectTextInput>,
) {
    fun validate() {
        label.validateProjectLabel()
        adminUiBaseUrl.validateHttpsUrl("adminUiBaseUrl")
        adminTimeZoneDefault.validateTimeZone()
        appDownloadLink.validateHttpsUrl("appDownloadLink")
        mapConfig.validate()
        appTheme.validate()
        storeCategoryIds.validateStoreCategoryIds()
        region.validate()
        texts.validateTexts()
    }
}

data class MapConfigInput(
    val initialFocus: Coordinates,
    val initialZoomLevel: Double,
) {
    fun validate() {
        initialFocus.validateMapCoordinates()
        initialZoomLevel.validateZoomLevel()
    }
}

data class AppThemeInput(
    /** An opaque sRGB color value (ARGB) */
    val primaryLightColor: Int,
    /** An opaque sRGB color value (ARGB) */
    val primaryDarkColor: Int,
) {
    fun validate() {
        primaryLightColor.validateOpaqueColor()
        primaryDarkColor.validateOpaqueColor()
    }
}

data class ProjectRegionInput(
    val name: String,
    val prefix: String,
    val regionIdentifier: String,
    val website: String,
) {
    fun validate() {
        name.validateRegionName()
        prefix.validateRegionPrefix()
        regionIdentifier.validateRegionIdentifier()
        website.validateRegionWebsite()
    }
}

private val PLAIN_TEXT_LABELS = setOf(
    ProjectTextLabel.DATA_PRIVACY_HEADLINE,
    ProjectTextLabel.PROJECT_NAME,
)
private val HTML_CHARACTERS_REGEX = Regex("[<>]")

data class ProjectTextInput(
    val label: ProjectTextLabel,
    val content: String,
) {
    fun validate() {
        content.validateTextContent(label)
    }
}

private fun String.validateProjectLabel() {
    if (length > PROJECT_LABEL_MAX_LENGTH || !PROJECT_LABEL_REGEX.matches(this)) {
        throw InvalidInputException("Invalid project label: $this")
    }
}

private fun String.validateTimeZone() {
    try {
        ZoneId.of(this)
    } catch (_: DateTimeException) {
        throw InvalidInputException("Invalid time zone: $this")
    }
}

private fun List<Int>.validateStoreCategoryIds() {
    if (isEmpty() || distinct().size != size) {
        throw InvalidInputException("Store categories must be non-empty and unique")
    }
}

private fun List<ProjectTextInput>.validateTexts() {
    forEach { it.validate() }
    if (distinctBy { it.label }.size != size) {
        throw InvalidInputException("Texts must be unique per label")
    }
    val missingLabels = ProjectTextLabel.entries - map { it.label }.toSet()
    if (missingLabels.isNotEmpty()) {
        throw InvalidInputException("Missing texts: ${missingLabels.joinToString()}")
    }
}

private fun Coordinates.validateMapCoordinates() {
    if (lat !in LATITUDE_RANGE || lng !in LONGITUDE_RANGE) {
        throw InvalidInputException("Invalid map coordinates")
    }
}

private fun Double.validateZoomLevel() {
    if (this !in ZOOM_LEVEL_RANGE) {
        throw InvalidInputException("Invalid map zoom level: $this")
    }
}

private fun Int.validateOpaqueColor() {
    if ((this ushr 24) != 0xFF) {
        throw InvalidInputException("App theme colors must be opaque")
    }
}

private fun String.validateRegionName() {
    if (isBlank() || length > REGION_NAME_MAX_LENGTH) {
        throw InvalidInputException("Invalid region name")
    }
}

private fun String.validateRegionPrefix() {
    if (isBlank() || length > REGION_PREFIX_MAX_LENGTH) {
        throw InvalidInputException("Invalid region prefix")
    }
}

private fun String.validateRegionIdentifier() {
    if (!REGION_IDENTIFIER_REGEX.matches(this)) {
        throw InvalidInputException("Invalid region identifier: $this")
    }
}

private fun String.validateRegionWebsite() {
    if (length > REGION_WEBSITE_MAX_LENGTH) {
        throw InvalidInputException("Region website is too long")
    }
    validateHttpsUrl("website")
}

private fun String.validateTextContent(label: ProjectTextLabel) {
    if (isBlank()) {
        throw InvalidInputException("Empty text passed for $label")
    }
    if (label in PLAIN_TEXT_LABELS && HTML_CHARACTERS_REGEX.containsMatchIn(this)) {
        throw InvalidInputException("HTML is not allowed for $label")
    }
}

private fun String.validateHttpsUrl(fieldName: String) {
    val uri = try {
        URI(this)
    } catch (_: Exception) {
        null
    }
    if (uri?.scheme != "https" || uri.host.isNullOrBlank()) {
        throw InvalidInputException("Invalid https url passed for $fieldName")
    }
}
