package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class FreinetConfig

@Serializable
@SerialName("FreinetConfig00")
data class FreinetConfig00(val host: String, val path: String, val portalId: String, val accessToken: String) :
    FreinetConfig()
