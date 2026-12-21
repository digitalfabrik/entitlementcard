package app.ehrenamtskarte.backend.graphql.application.types

import app.ehrenamtskarte.backend.graphql.application.types.primitives.Attachment
import app.ehrenamtskarte.backend.graphql.application.types.primitives.DateInput
import app.ehrenamtskarte.backend.graphql.application.types.primitives.ShortTextInput
import app.ehrenamtskarte.backend.graphql.exceptions.InvalidJsonException

data class WorkAtOrganization(
    val organization: Organization,
    val amountOfWork: Double,
    val responsibility: ShortTextInput,
    val workSinceDate: DateInput,
    @Deprecated("Use compensationAmount instead")
    val payment: Boolean? = null, // still used by Verein360
    val compensationAmount: Int? = null,
    val certificate: Attachment?,
    val isAlreadyVerified: Boolean?,
) : JsonFieldSerializable {
    init {
        organization.requireContactOrCertificate(certificate)

        if (payment == null && compensationAmount == null) {
            throw InvalidJsonException("Compensation amount must be set.")
        }
        if (compensationAmount != null && compensationAmount < 0) {
            throw InvalidJsonException("Compensation amount must not be negative.")
        }
    }

    override fun toJsonField(): JsonField =
        JsonField(
            "workAtOrganization",
            Type.Array,
            listOfNotNull(
                organization.toJsonField(),
                responsibility.toJsonField("responsibility"),
                JsonField("amountOfWork", Type.Number, amountOfWork),
                workSinceDate.toJsonField("workSinceDate"),
                payment?.let { JsonField("payment", Type.Boolean, it) },
                compensationAmount?.let { JsonField("compensationAmount", Type.Number, it) },
                certificate?.toJsonField("certificate"),
                JsonField(
                    "isAlreadyVerified",
                    Type.Boolean,
                    isAlreadyVerified ?: false,
                ),
            ),
        )
}
