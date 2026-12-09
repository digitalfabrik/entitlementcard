package app.ehrenamtskarte.backend.graphql.cards.types

import kotlin.time.Clock

data class CardVerificationResultModel(
    val valid: Boolean,
    val extendable: Boolean = false,
    val verificationTimeStamp: String = Clock.System.now().toString(),
)
