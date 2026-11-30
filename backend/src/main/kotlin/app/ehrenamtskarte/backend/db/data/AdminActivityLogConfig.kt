package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class AdminActivityLogConfig

@Serializable
@SerialName("AdminActivityLogConfig00")
class AdminAdminActivityLogConfigConfig00(
    // TODO Flesh out fields and make data class
) : AdminActivityLogConfig()
