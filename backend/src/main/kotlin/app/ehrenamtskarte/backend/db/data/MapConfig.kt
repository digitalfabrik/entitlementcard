package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class MapConfig

@Serializable
@SerialName("MapConfig00")
data class MapConfig00(
    /**
     * Originally `build-config:CommonBuildConfigType.mapInitialCoordinatesLat`
     */
    val initialFocus: Coordinates,
    /**
     * Originally `build-config:CommonBuildConfigType.mapInitialZoomLevel`
     */
    val initialZoomLevel: Double,
) : MapConfig()

@Serializable
data class Coordinates(
    val latitude: Double,
    val longitude: Double,
)
