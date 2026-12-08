package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class AdminCardCsvImportConfig

@Serializable
@SerialName("AdminCardCsvImportConfig00")
data class AdminCardCsvImportConfig00(
    /**
     * Default CSV column header name for the cardholder's name
     *
     * Originally `administration:ProjectConfig.card.nameColumnName`
     */
    val defaultNameColumnName: String = "Name",
    /**
     * Default CSV column header name for the card's expiry date
     *
     * Originally `administration:ProjectConfig.card.expiryColumnName`
     */
    val defaultExpiryColumnName: String = "Ablaufdatum",
    /**
     * Default CSV column header names for the card's extensions
     *
     * Originally `administration:ProjectConfig.card.extensionColumnNames`
     */
    val defaultExtensionColumnNames: List<String?>,
) : AdminCardCsvImportConfig()
