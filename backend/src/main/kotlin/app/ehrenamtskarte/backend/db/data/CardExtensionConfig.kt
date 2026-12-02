package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// TODO Define CSV default import column names

@Serializable
sealed class CardExtensionConfig

@Serializable
@SerialName("address_field_00")
class AddressExtensionConfig00 : CardExtensionConfig()

@Serializable
@SerialName("bavaria_00")
class BavariaExtensionConfig00 : CardExtensionConfig()

@Serializable
@SerialName("email_extension_00")
class EmailExtensionConfig00 : CardExtensionConfig()

@Serializable
@SerialName("freinet_00")
class FreinetExtensionConfig00 : CardExtensionConfig()

@Serializable
@SerialName("koblenz_00")
class KoblenzExtensionConfig00 : CardExtensionConfig()

@Serializable
@SerialName("nuremberg_00")
class NurembergExtensionConfig00 : CardExtensionConfig()

@Serializable
@SerialName("region_00")
class RegionExtensionConfig00 : CardExtensionConfig()

@Serializable
@SerialName("start_date_00")
class StartDateConfig00 : CardExtensionConfig()

@Serializable
@SerialName("birthday_00")
class BirthdayExtensionConfig00(
    val showBirthdayExtensionHint: Boolean,
) : CardExtensionConfig()

// TODO Define other extension classes
