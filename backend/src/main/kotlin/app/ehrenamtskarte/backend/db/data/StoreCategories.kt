package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class StoreCategories(val id: Int) {
    // TODO Add Categories

    @SerialName("category1")
    Category1(1),
}
