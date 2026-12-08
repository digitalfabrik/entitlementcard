package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class AdminCardCsvExportConfig

@Serializable
@SerialName("AdminCardCsvExportConfig00")
class AdminCardCsvExportConfig00(
    // TODO Flesh out fields and make data class
) : AdminCardCsvExportConfig()
