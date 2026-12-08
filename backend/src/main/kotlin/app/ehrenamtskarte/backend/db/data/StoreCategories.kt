package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class StoreCategories {
    // TODO Add Categories (do we need numeric IDs or do we use string IDs?)

    @SerialName("category1")
    Category1,
}
