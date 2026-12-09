package app.ehrenamtskarte.backend.graphql.application.types

import app.ehrenamtskarte.backend.graphql.application.types.primitives.DateInput
import app.ehrenamtskarte.backend.graphql.application.types.primitives.EmailInput
import app.ehrenamtskarte.backend.graphql.application.types.primitives.ShortTextInput
import app.ehrenamtskarte.backend.graphql.exceptions.InvalidJsonException
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

data class PersonalData(
    val salutation: ShortTextInput? = null,
    val forenames: ShortTextInput,
    val surname: ShortTextInput,
    val address: Address,
    val dateOfBirth: DateInput,
    val telephone: ShortTextInput?,
    val emailAddress: EmailInput,
) : JsonFieldSerializable {
    init {
        val maximumBirthDate = Clock.System.todayIn(TimeZone.of("Europe/Berlin")).minus(16, DateTimeUnit.YEAR)
        if (maximumBirthDate < dateOfBirth.getDate()) {
            throw InvalidJsonException("Date of birth must be at least 16 years ago.")
        }
    }

    fun fullName(): String = "${forenames.shortText} ${surname.shortText}"

    override fun toJsonField(): JsonField =
        JsonField(
            "personalData",
            Type.Array,
            listOfNotNull(
                salutation?.toJsonField("salutation", translatable = true),
                forenames.toJsonField("forenames"),
                surname.toJsonField("surname"),
                address.toJsonField(),
                dateOfBirth.toJsonField("dateOfBirth"),
                telephone?.toJsonField("telephone"),
                emailAddress.toJsonField("emailAddress"),
            ),
        )
}
