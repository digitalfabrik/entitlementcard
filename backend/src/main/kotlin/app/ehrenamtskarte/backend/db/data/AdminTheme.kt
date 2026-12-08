package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class AdminTheme

@Serializable
@SerialName("AdminTheme00")
data class AdminTheme00(
    val light: Palette00,
    val dark: Palette00,
) : AdminTheme()

@Serializable
@SerialName("Palette00")
data class Palette00(
    val primary: String,
    val secondary: String,
    val background: String,
    val text: String,
    val error: String,
    val success: String,
    val warning: String,
    val info: String,
)
