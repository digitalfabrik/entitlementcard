package app.ehrenamtskarte.backend.cards

import app.ehrenamtskarte.backend.IntegrationTest
import app.ehrenamtskarte.backend.db.entities.CardEntity
import app.ehrenamtskarte.backend.db.entities.Cards
import app.ehrenamtskarte.backend.db.entities.UserEntitlements
import app.ehrenamtskarte.backend.generated.VerifyCardInProjectV2
import app.ehrenamtskarte.backend.generated.enums.CodeType
import app.ehrenamtskarte.backend.generated.inputs.CardVerificationModelInput
import app.ehrenamtskarte.backend.graphql.cards.types.CardVerificationResultModel
import app.ehrenamtskarte.backend.graphql.shared.types.GraphQLExceptionCode
import app.ehrenamtskarte.backend.helper.TestData
import app.ehrenamtskarte.backend.helper.toDataObject
import app.ehrenamtskarte.backend.helper.toErrorObject
import app.ehrenamtskarte.backend.shared.utils.todayInSystemTimeZone
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import org.jetbrains.exposed.v1.jdbc.deleteAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.http.HttpStatus
import kotlin.io.encoding.Base64
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.fail

internal class VerifyCardTest : IntegrationTest() {
    data class VerifyCardTestCase(val createCard: () -> Int, val valid: Boolean, val extendable: Boolean)

    companion object {
        @JvmStatic
        fun verifyCardTestCases(): List<VerifyCardTestCase> =
            listOf(
                VerifyCardTestCase(
                    createCard = ::staticValidCardWithoutExpirationDay,
                    valid = true,
                    extendable = false,
                ),
                VerifyCardTestCase(
                    createCard = ::staticExpiredExtendableCard,
                    valid = false,
                    extendable = true,
                ),
                VerifyCardTestCase(
                    createCard = ::staticFutureNonExtendableCard,
                    valid = false,
                    extendable = false,
                ),
                VerifyCardTestCase(
                    createCard = ::staticRevokedExtendableCard,
                    valid = false,
                    extendable = true,
                ),
                VerifyCardTestCase(
                    createCard = ::dynamicExtendableCardWithoutTotpSecret,
                    valid = false,
                    extendable = true,
                ),
            )

        private fun staticValidCardWithoutExpirationDay(): Int {
            val userId = TestData.createUserEntitlement()
            return TestData.createStaticCard(
                entitlementId = userId,
                expirationDay = null,
            )
        }

        private fun staticExpiredExtendableCard(): Int {
            val userId = TestData.createUserEntitlement(endDate = todayInSystemTimeZone().plus(2, DateTimeUnit.MONTH))
            return TestData.createStaticCard(
                entitlementId = userId,
                expirationDay = todayInSystemTimeZone().minus(1, DateTimeUnit.MONTH).toEpochDays(),
            )
        }

        private fun staticFutureNonExtendableCard(): Int {
            val userId = TestData.createUserEntitlement(endDate = todayInSystemTimeZone().plus(1, DateTimeUnit.MONTH))
            return TestData.createStaticCard(
                entitlementId = userId,
                startDay = todayInSystemTimeZone().plus(1, DateTimeUnit.MONTH).toEpochDays(),
                expirationDay = todayInSystemTimeZone().plus(2, DateTimeUnit.MONTH).toEpochDays(),
            )
        }

        private fun staticRevokedExtendableCard(): Int {
            val userId = TestData.createUserEntitlement(endDate = todayInSystemTimeZone().plus(2, DateTimeUnit.MONTH))
            return TestData.createStaticCard(
                entitlementId = userId,
                expirationDay = todayInSystemTimeZone().plus(1, DateTimeUnit.MONTH).toEpochDays(),
                revoked = true,
            )
        }

        private fun dynamicExtendableCardWithoutTotpSecret(): Int {
            val userId = TestData.createUserEntitlement(endDate = todayInSystemTimeZone().plus(2, DateTimeUnit.MONTH))
            return TestData.createDynamicCard(
                entitlementId = userId,
                expirationDay = todayInSystemTimeZone().plus(1, DateTimeUnit.MONTH).toEpochDays(),
                totpSecret = null,
            )
        }
    }

    @BeforeEach
    fun cleanUp() {
        transaction {
            Cards.deleteAll()
            UserEntitlements.deleteAll()
        }
    }

    @ParameterizedTest
    @MethodSource("verifyCardTestCases")
    fun `should return whether the card is valid and extendable`(testCase: VerifyCardTestCase) {
        val card = transaction {
            CardEntity.findById(testCase.createCard()) ?: fail("Test card has not been created")
        }
        val query = createQuery(
            cardInfoHash = Base64.encode(card.cardInfoHash),
            codeType = CodeType.valueOf(card.codeType.name),
        )
        val response = postGraphQL(query)

        assertEquals(HttpStatus.OK, response.statusCode)

        val verificationResult = response.toDataObject<CardVerificationResultModel>()

        assertEquals(testCase.valid, verificationResult.valid)
        assertEquals(testCase.extendable, verificationResult.extendable)
    }

    @Test
    fun `should return valid = false and extendable = false when the card doesn't exist`() {
        val query = createQuery(
            cardInfoHash = Base64.encode(Random.nextBytes(20)),
            codeType = CodeType.STATIC,
        )
        val response = postGraphQL(query)

        assertEquals(HttpStatus.OK, response.statusCode)

        val verificationResult = response.toDataObject<CardVerificationResultModel>()

        assertEquals(false, verificationResult.valid)
        assertEquals(false, verificationResult.extendable)
    }

    @Test
    fun `should return an error when project does not exist`() {
        val query = createQuery(
            project = "non-existent.sozialpass.app",
            cardInfoHash = "qwerty",
            codeType = CodeType.STATIC,
        )
        val response = postGraphQL(query)

        assertEquals(HttpStatus.OK, response.statusCode)

        val error = response.toErrorObject()

        assertEquals("Project 'non-existent.sozialpass.app' not found", error.message)
        assertEquals(GraphQLExceptionCode.PROJECT_NOT_FOUND, error.extensions.code)
    }

    private fun createQuery(
        project: String = "koblenz.sozialpass.app",
        cardInfoHash: String,
        codeType: CodeType,
        totp: Int? = null,
    ): VerifyCardInProjectV2 {
        val variables = VerifyCardInProjectV2.Variables(
            project = project,
            card = CardVerificationModelInput(cardInfoHash, codeType, totp),
        )
        return VerifyCardInProjectV2(variables)
    }
}
