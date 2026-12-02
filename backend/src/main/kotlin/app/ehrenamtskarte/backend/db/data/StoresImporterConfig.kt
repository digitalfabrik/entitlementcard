package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class StoresImporterConfig

@Serializable
@SerialName("EakStoresImporterConfig00")
data class EakStoresImporterConfig00(
    val importUrl: String,
    // TODO What is this for actually
    val filteredStores: String,
)
