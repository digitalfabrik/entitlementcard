package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class MatomoConfig

@Serializable
@SerialName("MatomoConfig00")
data class MatomoConfig00(
    val siteId: Int,
    /** TODO Do we need a separate token for each project? */
    val accessToken: String,
) : MatomoConfig()
