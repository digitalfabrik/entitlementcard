package app.ehrenamtskarte.backend.db.entities

import app.ehrenamtskarte.backend.db.columns.EnumerationWithDbValue
import app.ehrenamtskarte.backend.db.columns.enumerationByValue
import app.ehrenamtskarte.backend.db.data.AdminActivityLogConfig
import app.ehrenamtskarte.backend.db.data.AdminCardCsvExportConfig
import app.ehrenamtskarte.backend.db.data.AdminCardCsvImportConfig
import app.ehrenamtskarte.backend.db.data.AdminFeatureFlags
import app.ehrenamtskarte.backend.db.data.AppFeatureFlag
import app.ehrenamtskarte.backend.db.data.CardBranding
import app.ehrenamtskarte.backend.db.data.CardConfig
import app.ehrenamtskarte.backend.db.data.CardExtensionConfig
import app.ehrenamtskarte.backend.db.data.FreinetConfig
import app.ehrenamtskarte.backend.db.data.IconSet
import app.ehrenamtskarte.backend.db.data.MapConfig
import app.ehrenamtskarte.backend.db.data.StoreCategories
import app.ehrenamtskarte.backend.db.data.StoresImporterConfig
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

    // admin

    /**
     * Activity log config or null, if disabled
     *
     * Originally `administration:ProjectConfig.activityLogConfig`
     */
    val adminActivityLogConfig = jsonb<AdminActivityLogConfig>("adminActivityLogConfig", Json.Default).nullable()

    /**
     * App feature flags
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally `administration:ProjectConfig.activation.featureFlags`
     */
    val adminFeatureFlags = jsonb<AdminFeatureFlags>("adminFeatureFlags", Json.Default).nullable()

    /**
     * Base URL for the admin web UI
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally `backend:ProjectConfig.administrationBaseUrl`.
     */
    val adminUiBaseUrl = text("adminUiBaseUrl").nullable()

    /**
     * Basic card config
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally `administration:ProjectConfig.cardConfig`
     */
    val adminCardConfig = jsonb<CardConfig>("adminCardConfig", Json.Default).nullable()

    /**
     * Card extensions and their config
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally `administration:ProjectConfig.card.extensions`
     */
    val adminCardExtensionsConfig =
        jsonb<Array<CardExtensionConfig>>("adminCardExtensionsConfig", Json.Default).nullable()

    /**
     * Config for the admin's card CSV import feature
     *
     * TODO Remove nullable when all rows have a value
     */
    val adminCardCsvImportConfig = jsonb<AdminCardCsvImportConfig>("adminCardCsvImportConfig", Json.Default).nullable()

    /**
     * Config for the admin's card CSV export feature, or null, if disabled
     */
    val adminCardCsvExportConfig = jsonb<AdminCardCsvExportConfig>("adminCardCsvExportConfig", Json.Default).nullable()

    /**
     * Freinet config data
     *
     * Originally [app.ehrenamtskarte.backend.config.FreinetConfig]
     */
    var adminFreinetConfig = jsonb<FreinetConfig>("adminFreinetConfig", Json.Default).nullable()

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
     * Card branding config
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally `build-config:CommonBuildConfigType.cardBranding`
     */
    val appCardBranding = jsonb<CardBranding>("appCardBranding", Json.Default).nullable()

    /**
     * Download location for the app
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally `administration:ProjectConfig.activation.downloadLink`.
     */
    val appDownloadLink = text("appDownloadLink").nullable()

    /**
     * App feature flags
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally `administration:ProjectConfig.activation.featureFlags`
     */
    val appFeatureFlags = jsonb<List<AppFeatureFlag>>("appFeatureFlags", Json.Default).nullable()

    /**
     * Map config
     *
     * TODO Remove nullable when all rows have a value
     */
    val appMapConfig = jsonb<MapConfig>("appMapConfig", Json.Default).nullable()

    // Service only

    /**
     * Store importer config
     *
     * TODO Remove nullable when all rows have a value
     *
     * Originally [app.ehrenamtskarte.backend.import.stores.ImportConfig]
     */
    val serviceStoresImporterConfig =
        jsonb<StoresImporterConfig>("serviceStoresImporterConfig", Json.Default).nullable()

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

    var adminActivityLogConfig by Projects.adminActivityLogConfig
    var adminFeatureFlags by Projects.adminFeatureFlags
    var adminUiBaseUrl by Projects.adminUiBaseUrl
    var adminCardConfig by Projects.adminCardConfig
    var adminCardExtensionsConfig by Projects.adminCardExtensionsConfig
    var adminCardCsvImportConfig by Projects.adminCardCsvImportConfig
    var adminCardCsvExportConfig by Projects.adminCardCsvExportConfig
    var adminFreinetConfig by Projects.adminFreinetConfig
    var adminTimeZoneDefault by Projects.adminTimeZoneDefault

    var appCardBranding by Projects.appCardBranding
    var appDownloadLink by Projects.appDownloadLink
    var appFeatureFlags by Projects.appFeatureFlags
    var appMapConfig by Projects.appMapConfig

    var serviceStoresImporterConfig by Projects.serviceStoresImporterConfig

    var sharedAppLocales by Projects.sharedAppLocales
    var sharedProjectIconSet by Projects.sharedProjectIconSet
    var sharedStoreCategories by Projects.sharedStoreCategories
}
