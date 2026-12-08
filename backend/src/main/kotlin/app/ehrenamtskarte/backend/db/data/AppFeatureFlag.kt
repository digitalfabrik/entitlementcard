package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class AppFeatureFlag

@Serializable
@SerialName("AppFeatureFlag00")
class AppFeatureFlag00(
    // TODO Define the feature flags and make data class
) : AppFeatureFlag()
