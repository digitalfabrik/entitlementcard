package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.Serializable

@Serializable
data class IconSet(
    // TODO Is this a file path?
    val lightScalable: String,
    // TODO Is this a file path?
    val darkScalable: String,
)
