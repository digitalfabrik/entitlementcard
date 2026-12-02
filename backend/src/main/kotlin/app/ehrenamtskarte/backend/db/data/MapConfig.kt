package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.Serializable

@Serializable
data class MapConfig(
    /**
     * Originally `build-config:CommonBuildConfigType.mapInitialCoordinatesLat`
     */
    val initialLatitude: Double,
    /**
     * Originally `build-config:CommonBuildConfigType.mapInitialCoordinatesLng`
     */
    val initialLongitude: Double,
    /**
     * Originally `build-config:CommonBuildConfigType.mapInitialZoomLevel`
     */
    val initialZoomLevel: Double,
    /**
     * Originally `build-config:CommonBuildConfigType.mapAttribution.text`
     */
    val attributionName: String,
    /**
     * Originally `build-config:CommonBuildConfigType.mapAttribution.url`
     */
    val attributionUrl: String,
)
