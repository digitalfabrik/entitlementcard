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
private const val MIN_ZOOM_LEVEL = 4.0
private const val MAX_ZOOM_LEVEL = 18.0

val SUPPORTED_APP_LOCALES = listOf("de", "en")

private val PROJECT_LABEL_REGEX = Regex("^[a-z0-9]+(-[a-z0-9]+)*(\\.[a-z0-9]+(-[a-z0-9]+)*)+$")
private val REGION_IDENTIFIER_REGEX = Regex("^\\d{5}$")

data class ProjectInput(
    val label: String,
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
        if (label.length > PROJECT_LABEL_MAX_LENGTH || !PROJECT_LABEL_REGEX.matches(label)) {
            throw InvalidInputException("Invalid project label: $label")
        }
        requireHttpsUrl("adminUiBaseUrl", adminUiBaseUrl)
        requireHttpsUrl("appDownloadLink", appDownloadLink)
        try {
            ZoneId.of(adminTimeZoneDefault)
        } catch (_: DateTimeException) {
            throw InvalidInputException("Invalid time zone: $adminTimeZoneDefault")
        }
        mapConfig.validate()
        appTheme.validate()
        if (storeCategoryIds.isEmpty() || storeCategoryIds.distinct().size != storeCategoryIds.size) {
            throw InvalidInputException("Store categories must be non-empty and unique")
        }
        region.validate()
        validateTexts()
    }

    private fun validateTexts() {
        texts.forEach { it.validate() }
        if (texts.distinctBy { it.label }.size != texts.size) {
            throw InvalidInputException("Texts must be unique per label")
        }
        val missingLabels = ProjectTextLabel.entries - texts.map { it.label }.toSet()
        if (missingLabels.isNotEmpty()) {
            throw InvalidInputException("Missing texts: ${missingLabels.joinToString()}")
        }
    }
}

data class MapConfigInput(
    val initialFocus: Coordinates,
    val initialZoomLevel: Double,
) {
    fun validate() {
        if (initialFocus.lat !in -90.0..90.0 || initialFocus.lng !in -180.0..180.0) {
            throw InvalidInputException("Invalid map coordinates")
        }
        if (initialZoomLevel !in MIN_ZOOM_LEVEL..MAX_ZOOM_LEVEL) {
            throw InvalidInputException("Invalid map zoom level: $initialZoomLevel")
        }
    }
}

data class AppThemeInput(
    /** An opaque sRGB color value (ARGB) */
    val primaryLightColor: Int,
    /** An opaque sRGB color value (ARGB) */
    val primaryDarkColor: Int,
) {
    fun validate() {
        if (!isOpaque(primaryLightColor) || !isOpaque(primaryDarkColor)) {
            throw InvalidInputException("App theme colors must be opaque")
        }
    }

    private fun isOpaque(argbColor: Int): Boolean = (argbColor ushr 24) == 0xFF
}

data class ProjectRegionInput(
    val name: String,
    val prefix: String,
    val regionIdentifier: String,
    val website: String,
) {
    fun validate() {
        if (name.isBlank() || name.length > REGION_NAME_MAX_LENGTH) {
            throw InvalidInputException("Invalid region name")
        }
        if (prefix.isBlank() || prefix.length > REGION_PREFIX_MAX_LENGTH) {
            throw InvalidInputException("Invalid region prefix")
        }
        if (!REGION_IDENTIFIER_REGEX.matches(regionIdentifier)) {
            throw InvalidInputException("Invalid region identifier: $regionIdentifier")
        }
        if (website.length > REGION_WEBSITE_MAX_LENGTH) {
            throw InvalidInputException("Region website is too long")
        }
        requireHttpsUrl("website", website)
    }
}

private val PLAIN_TEXT_LABELS = setOf(
    ProjectTextLabel.DATA_PRIVACY_HEADLINE,
    ProjectTextLabel.PROJECT_NAME,
    ProjectTextLabel.SENDER_NAME,
)
private val HTML_CHARACTERS_REGEX = Regex("[<>]")

data class ProjectTextInput(
    val label: ProjectTextLabel,
    val content: String,
) {
    fun validate() {
        if (content.isBlank()) {
            throw InvalidInputException("Empty text passed for $label")
        }
        if (label in PLAIN_TEXT_LABELS && HTML_CHARACTERS_REGEX.containsMatchIn(content)) {
            throw InvalidInputException("HTML is not allowed for $label")
        }
    }
}

private fun requireHttpsUrl(fieldName: String, value: String) {
    val uri = try {
        URI(value)
    } catch (_: Exception) {
        null
    }
    if (uri?.scheme != "https" || uri.host.isNullOrBlank()) {
        throw InvalidInputException("Invalid https url passed for $fieldName")
    }
}
