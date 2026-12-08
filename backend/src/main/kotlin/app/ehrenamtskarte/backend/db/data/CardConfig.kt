package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Duration

@Serializable
sealed class CardConfig

@Serializable
@SerialName("CardConfig00")
data class CardConfig00(
    /**
     * Card creation via admin is enabled
     *
     * Originally `administration:ProjectConfig.cardCreation`
     */
    val creation: Boolean,
    /**
     * Default validity of new cards
     *
     * Originally `administration:ProjectConfig.defaultValidity`
     */
    val defaultValidity: Duration,
    /**
     * Enable static QR code for cards
     *
     * Originally `administration:ProjectConfig.staticQrCodesEnabled`
     */
    val staticQrCode: Boolean,
    /**
     * Card self-service via admin is enabled
     *
     * Originally `administration:ProjectConfig.selfServiceEnabled`
     */
    val selfService: Boolean,
) : CardConfig()
