package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.Serializable

@Serializable
data class Environment<T>(
    val showcase: T,
    val production: T,
    val local: T,
    val staging: T,
)
