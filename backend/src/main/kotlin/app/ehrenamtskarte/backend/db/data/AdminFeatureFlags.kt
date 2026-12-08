package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class AdminFeatureFlags

@Serializable
@SerialName("AdminFeatureFlags00")
data class AdminFeatureFlags00(
    /**
     * Enable remote usage of the admin API with access tokens
     *
     * Originally `administration:ProjectConfig.applicationFeature.applicationUsableWithApiToken`
     */
    val apiRemoteAccess: Boolean,
    /**
     * Enable CSV export of applications
     *
     * Originally `administration:ProjectConfig.applicationFeature.csvExport`
     */
    val applicationCsvExport: Boolean,
    /**
     * Card statistics enabled
     *
     * Originally `administration:ProjectConfig.cardStatistics`
     */
    val cardStatistics: Boolean,
    /**
     * Store management enabled
     *
     * TODO Provide fields in a nullable jsonb column
     *
     * Originally `administration:ProjectConfig.storesManagement`
     */
    val storeManagement: Boolean,
    /**
     * Enable user import API
     *
     * Originally `administration:ProjectConfig.userImportApiEnabled`
     */
    val userImportApi: Boolean,
) : AdminFeatureFlags()
