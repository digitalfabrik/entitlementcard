package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class AppFeatureFlag

@Serializable
@SerialName("AppFeatureFlag1")
data class AppFeatureFlag1(
    val parameter1: String,
) : AppFeatureFlag()
