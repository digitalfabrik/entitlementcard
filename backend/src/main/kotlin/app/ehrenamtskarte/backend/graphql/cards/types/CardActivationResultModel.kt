package app.ehrenamtskarte.backend.graphql.cards.types

import kotlin.time.Clock

@Suppress("ktlint:standard:enum-entry-name-case")
enum class ActivationState {
    success,
    did_not_overwrite_existing,
    revoked,
    not_found,
    wrong_secret,
    expired,
}

data class CardActivationResultModel(
    val activationState: ActivationState,
    val totpSecret: String? = null,
    val activationTimeStamp: String = Clock.System.now().toString(),
)
