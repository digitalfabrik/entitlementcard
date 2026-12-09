package app.ehrenamtskarte.backend.db.entities

import app.ehrenamtskarte.backend.db.columns.EnumerationWithDbValue
import app.ehrenamtskarte.backend.db.columns.enumerationByValue
import app.ehrenamtskarte.backend.db.data.AppTheme
import app.ehrenamtskarte.backend.db.data.IconSet
import app.ehrenamtskarte.backend.db.data.MapConfig
import app.ehrenamtskarte.backend.db.data.StoreCategories
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.json.jsonb

enum class ProjectType(override val dbValue: String) : EnumerationWithDbValue {
    Individual("individual"),
    Collective("collective"),
}

enum class ProjectState(override val dbValue: String) : EnumerationWithDbValue {
    Onboarding("onboarding"),
    Active("active"),
    Offboarding("offboarding"),
}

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

    /** The project type */
    val type = enumerationByValue<ProjectType>("type")

    /** Whether the project is active for end users */
    val state = enumerationByValue<ProjectState>("state")

    // admin

    /**
     * Base URL for the admin web UI
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally `backend:ProjectConfig.administrationBaseUrl`.
     */
    val adminUiBaseUrl = text("adminUiBaseUrl").nullable()

    /**
     * Default timezone for interpreting underspecified date/time fields, such as in CVS imports
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally [app.ehrenamtskarte.backend.config.ProjectConfig.timezone]
     */
    val adminTimeZoneDefault = varchar("adminTimeZoneDefault", 32).nullable()

    // app related

    /**
     * Download location for the app
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally `administration:ProjectConfig.activation.downloadLink`.
     */
    val appDownloadLink = text("appDownloadLink").nullable()

    /**
     * App theme config
     *
     * TODO Remove nullable when all rows have a value
     */
    val appTheme = jsonb<AppTheme>("appTheme", Json.Default).nullable()

    /**
     * Map config
     *
     * TODO Remove nullable when all rows have a value
     */
    val appMapConfig = jsonb<MapConfig>("appMapConfig", Json.Default).nullable()

    // Shared

    /**
     * Supported locales
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally:
     * - `build-config:CommonBuildConfigType.locales`
     * - `administration:ProjectConfig.locales`
     */
    var sharedAppLocales = jsonb<Array<String>>("sharedAppLocales", Json.Default).nullable()

    /**
     * The icon set for the project.
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally: `build-configs:CommonBuildCOnfigType.iconInAboutTab`
     */
    val sharedProjectIconSet = jsonb<IconSet>("uiProjectIconSet", Json.Default).nullable()

    /**
     * Store categories offered in the app
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally `build-configs:CommonBuildConfigType.categories`
     */
    val sharedStoreCategories = jsonb<List<StoreCategories>>("sharedStoreCategories", Json.Default).nullable()
}

class ProjectEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<ProjectEntity>(Projects)

    var label by Projects.label
    var type by Projects.type
    var state by Projects.state

    var adminUiBaseUrl by Projects.adminUiBaseUrl
    var adminTimeZoneDefault by Projects.adminTimeZoneDefault

    var appDownloadLink by Projects.appDownloadLink
    var appTheme by Projects.appTheme
    var appMapConfig by Projects.appMapConfig

    var sharedAppLocales by Projects.sharedAppLocales
    var sharedProjectIconSet by Projects.sharedProjectIconSet
    var sharedStoreCategories by Projects.sharedStoreCategories
}
