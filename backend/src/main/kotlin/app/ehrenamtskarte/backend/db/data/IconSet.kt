package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.Serializable

/**
 * TODO How can the reverse proxy be configured to serve these file reverences?
 */
@Serializable
data class IconSet(
    val lightScalable: String,
    val darkScalable: String,
)
