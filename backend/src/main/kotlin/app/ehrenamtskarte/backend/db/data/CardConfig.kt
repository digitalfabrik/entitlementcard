package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Duration

@Serializable
sealed class CardConfig

@Serializable
@SerialName("CardConfig00")
data class CardConfig00(
    val defaultValidity: Duration,
) : CardConfig()
