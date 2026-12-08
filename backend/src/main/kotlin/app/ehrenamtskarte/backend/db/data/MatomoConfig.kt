package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class MatomoConfig

@Serializable
@SerialName("MatomoConfig00")
data class MatomoConfig00(
    val siteId: Int,
    val accessToken: String,
) : MatomoConfig()
