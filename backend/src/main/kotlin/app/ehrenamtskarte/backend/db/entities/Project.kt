package app.ehrenamtskarte.backend.db.entities

import app.ehrenamtskarte.backend.db.data.AdminActivityLogConfig
import app.ehrenamtskarte.backend.db.data.AdminCardCsvExportConfig
import app.ehrenamtskarte.backend.db.data.AdminCardCsvImportConfig
import app.ehrenamtskarte.backend.db.data.AppFeatureFlag
import app.ehrenamtskarte.backend.db.data.CardBranding
import app.ehrenamtskarte.backend.db.data.CardConfig
import app.ehrenamtskarte.backend.db.data.CardExtensionConfig
import app.ehrenamtskarte.backend.db.data.Environment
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

    // admin

    /**
     * Activity log config or null, if disabled
     *
     * Originally `administration:ProjectConfig.activityLogConfig`
     */
    val adminActivityLogConfig = jsonb<AdminActivityLogConfig>("adminActivityLogConfig", Json.Default).nullable()

    /**
     * Base URL for the admin API
     *
     * Originally inferred from `administration:getApiBaseUrl()`.
     */
    val adminApiBaseUrl = text("adminApiBaseUrl")

    /**
     * Enable remote usage of the admin API with access tokens
     *
     * Originally `administration:ProjectConfig.applicationFeature.applicationUsableWithApiToken`
     */
    val adminApiRemoteAccess = bool("adminApiRemoteAccess")

    /**
     * Enable CSV export of applications
     *
     * Originally `administration:ProjectConfig.applicationFeature.csvExport`
     */
    val adminApplicationCsvExport = bool("adminApplicationCsvExport")

    /**
     * Base URL for the admin web UI
     *
     * Originally `backend:ProjectConfig.administrationBaseUrl`.
     */
    val adminUiBaseUrl = text("adminUiBaseUrl")

    /**
     * Basic card config
     *
     * Originally `administration:ProjectConfig.cardConfig`
     */
    val adminCardConfig = jsonb<CardConfig>("adminCardConfig", Json.Default)

    /**
     * Card extensions and their config
     *
     * Originally `administration:ProjectConfig.card.extensions`
     */
    val adminCardExtensionsConfig = jsonb<Array<CardExtensionConfig>>("adminCardExtensionsConfig", Json.Default)

    /**
     * Card creation via admin is enabled
     *
     * Originally `administration:ProjectConfig.cardCreation`
     */
    val adminCardCreation = bool("adminCardCreation")

    /**
     * Config for the admin's card CSV import feature
     */
    val adminCardCvsImportConfig = jsonb<AdminCardCsvImportConfig>("adminCardCvsImportConfig", Json.Default)

    /**
     * Config for the admin's card CSV export feature, or null, if disabled
     */
    val adminCardCsvExport = jsonb<AdminCardCsvExportConfig>("adminCardCsvExportConfig", Json.Default).nullable()

    /**
     * Card self-service via admin is enabled
     *
     * Originally `administration:ProjectConfig.selfServiceEnabled`
     */
    val adminCardSelfService = bool("adminCardSelfService")

    /**
     * Enable static QR code for cards
     *
     * Originally `administration:ProjectConfig.staticQrCodesEnabled`
     */
    val adminCardStaticQrCode = bool("adminCardStaticQrCode")

    /**
     * Card statistics enabled
     *
     * Originally `administration:ProjectConfig.cardStatistics`
     */
    val adminCardStatistics = bool("adminCardStatistics")

    /**
     * Freinet config data
     *
     * Originally [app.ehrenamtskarte.backend.config.FreinetConfig]
     */
    var adminFreinetConfig = jsonb<FreinetConfig>("adminFreinetConfig", Json.Default).nullable()

    /**
     * Freinet CSV import enabled
     *
     * Originally `administration:ProjectConfig.freinetCSVImportEnabled`
     *
     * TODO Is this always enabled if [adminFreinetConfig] is provided?
     */
    val adminFreinetCsvImportEnabled = bool("adminFreinetCsvImportEnabled")

    /**
     * Freinet data transfer enabled
     *
     * TODO Is this always enabled if [adminFreinetConfig] is provided?
     *
     * Originally `administration:ProjectConfig.freinetDataTransferEnabled`
     */
    val adminFreinetDataTransferEnabled = bool("adminFreinetDataTransferEnabled")

    /**
     * Store management enabled
     *
     * TODO Provide fields in a nullable jsonb column
     *
     * Originally `administration:ProjectConfig.storesManagement`
     */
    val adminStoreManagement = bool("adminStoreManagement")

    /**
     * Default timezone for interpreting underspecified date/time fields, such as in CVS imports
     *
     * Originally [app.ehrenamtskarte.backend.config.ProjectConfig.timezone]
     */
    val adminTimeZoneDefault = varchar("adminTimeZoneDefault", 32)

    /**
     * Enable user import API
     *
     * Originally `administration:ProjectConfig.userImportApiEnabled`
     */
    val adminUserImportApi = bool("adminUserImportApi")

    // app related

    /**
     * Base URL for the app API
     *
     * Originally `administration:ProjectConfig.activation.backendUrl`.
     *
     * TODO At least the initial (`production`) value needs to be known by the app
     * TODO Do we need all environments' values here`
     */
    val appApiBaseUrl = jsonb<Environment<String>>("appApiBaseUrl", Json.Default)

    /**
     * Card branding config
     *
     * Originally `build-config:CommonBuildConfigType.cardBranding`
     */
    val appCardBranding = jsonb<CardBranding>("appCardBranding", Json.Default)

    /**
     * Download location for the app
     *
     * Originally `administration:ProjectConfig.activation.downloadLink`.
     *
     * TODO Is there a default value? If yes, provide one in the global config.
     */
    val appDownloadLink = text("appDownloadLink")

    /**
     * App feature flags
     *
     * Originally `administration:ProjectConfig.activation.featureFlags`
     */
    val appFeatureFlags = jsonb<List<AppFeatureFlag>>("appFeatureFlags", Json.Default)

    /**
     * Map config
     */
    val appMapConfig = jsonb<MapConfig>("appMapConfig", Json.Default)

    // Service only

    /**
     * Store importer config
     *
     * Originally [app.ehrenamtskarte.backend.import.stores.ImportConfig]
     */
    val serviceStoresImporterConfig = jsonb<StoresImporterConfig>("serviceStoresImporterConfig", Json.Default)

    // Shared

    /**
     * Supported locales
     *
     * Originally:
     * - `build-config:CommonBuildConfigType.locales`
     * - `administration:ProjectConfig.locales`
     */
    var sharedAppLocales = jsonb<Array<String>>("sharedAppLocales", Json.Default)

    /**
     * The data privacy text headline
     *
     * Originally: `build-configs:ProjectConfig.dataPrivacyHeadline
     */
    val sharedDataPrivacyHeadline = reference("sharedDataPrivacyHeadline", TranslatedVersionedText)

    /**
     * The data privacy text content
     *
     * Originally: `build-configs:ProjectConfig.dataPrivacyContent
     */
    val sharedDataPrivacyContent = reference("sharedDataPrivacyContent", TranslatedVersionedText)

    /**
     * The data privacy text policy url
     *
     * Originally: `build-configs:CommonBuildCOnfigType.dataPrivacyPolicyUrl`
     *
     * TODO Do we need both [sharedDataPrivacyContent] and this?
     */
    val sharedDataPrivacyPolicyUrl = reference("sharedDataPrivacyPolicyUrl", TranslatedVersionedText)

    /**
     * The legal disclaimer text
     *
     * Originally: `build-configs:ProjectConfig.disclaimerText`
     */
    val sharedDisclaimerText = reference("sharedDisclaimerText", TranslatedVersionedText)

    /**
     * The icon set for the project.
     *
     * Originally: `build-configs:CommonBuildCOnfigType.iconInAboutTab`
     */
    val sharedProjectIconSet = jsonb<IconSet>("uiProjectIconSet", Json.Default)

    /**
     * A concise project name for displaying
     *
     * Originally: [app.ehrenamtskarte.backend.config.ProjectConfig.administrationName]
     */
    val sharedProjectName = text("sharedProjectName")

    /**
     * The publisher's legal text content
     *
     * Originally: `build-configs:CommonBuildCOnfigType.publisherText`
     */
    val sharedPublisherText = reference("sharedPublisherText", TranslatedVersionedText)

    /**
     * The publisher's address
     *
     * Originally: `build-configs:CommonBuildCOnfigType.publisherAddress`
     */
    val sharedPublisherAddress = reference("sharedPublisherAddress", TranslatedVersionedText)

    /**
     * Generic sender name for messages/emails
     *
     * Originally [app.ehrenamtskarte.backend.config.ProjectConfig.administrationName].
     */
    val sharedSenderName = reference("sharedSenderName", TranslatedVersionedText)

    /**
     * Generic sender signature for messages/emails
     *
     * Originally: [app.ehrenamtskarte.backend.config.ProjectConfig.emailSignature]
     */
    val sharedSenderSignature = reference("sharedSenderSignature", TranslatedVersionedText)

    /**
     * Store categories offered in the app
     *
     * Originally `build-configs:CommonBuildConfigType.categories`
     */
    val sharedStoreCategories = jsonb<List<StoreCategories>>("sharedStoreCategories", Json.Default)
}

class ProjectEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<ProjectEntity>(Projects)

    var label by Projects.label

    // TODO Define delegates
}
