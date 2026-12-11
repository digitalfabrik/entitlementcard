package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class AppTheme

// TODO Refine these values, see also https://github.com/digitalfabrik/entitlementcard/issues/3192
@Serializable
@SerialName("AppTheme00")
class AppTheme00(
    /** An sRGB color value (ARGB) */
    val primaryLightColor: Int,
    /** An sRGB color value (ARGB) */
    val primaryDarkColor: Int,
) : AppTheme()
