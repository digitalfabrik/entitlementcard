package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.Serializable

@Serializable
data class IconSet(
    val lightScalable: String,
    val darkScalable: String,
    // TODO Maybe define pixel versions for common sizes as well
)
