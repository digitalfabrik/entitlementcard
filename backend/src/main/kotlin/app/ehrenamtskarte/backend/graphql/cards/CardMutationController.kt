package app.ehrenamtskarte.backend.graphql.cards

import Card
import app.ehrenamtskarte.backend.config.BackendConfiguration
import app.ehrenamtskarte.backend.db.entities.ApplicationEntity
import app.ehrenamtskarte.backend.db.entities.CodeType
import app.ehrenamtskarte.backend.db.entities.RegionEntity
import app.ehrenamtskarte.backend.db.entities.TOTP_SECRET_LENGTH
import app.ehrenamtskarte.backend.db.entities.mayCreateCardInRegion
import app.ehrenamtskarte.backend.db.entities.mayDeleteCardInRegion
import app.ehrenamtskarte.backend.db.entities.maySendMailsInRegion
import app.ehrenamtskarte.backend.db.entities.mayUpdateApplicationsInRegion
import app.ehrenamtskarte.backend.db.repositories.CardRepository
import app.ehrenamtskarte.backend.db.repositories.UserEntitlementsRepository
import app.ehrenamtskarte.backend.graphql.auth.requireAuthContext
import app.ehrenamtskarte.backend.graphql.cards.types.ActivationState
import app.ehrenamtskarte.backend.graphql.cards.types.CardActivationResultModel
import app.ehrenamtskarte.backend.graphql.cards.types.CardCreationConfirmationMailInput
import app.ehrenamtskarte.backend.graphql.cards.types.CardCreationConfirmationMailResult
import app.ehrenamtskarte.backend.graphql.cards.types.CardCreationResultModel
import app.ehrenamtskarte.backend.graphql.cards.types.DynamicActivationCodeResult
import app.ehrenamtskarte.backend.graphql.cards.types.StaticVerificationCodeResult
import app.ehrenamtskarte.backend.graphql.cards.utils.CardVerifier
import app.ehrenamtskarte.backend.graphql.cards.utils.KoblenzUser
import app.ehrenamtskarte.backend.graphql.cards.utils.PEPPER_LENGTH
import app.ehrenamtskarte.backend.graphql.cards.utils.QRCodeUtil
import app.ehrenamtskarte.backend.graphql.cards.utils.hash
import app.ehrenamtskarte.backend.graphql.exceptions.InvalidCardHashException
import app.ehrenamtskarte.backend.graphql.exceptions.InvalidInputException
import app.ehrenamtskarte.backend.graphql.exceptions.InvalidQrCodeSize
import app.ehrenamtskarte.backend.graphql.exceptions.MailNotSentException
import app.ehrenamtskarte.backend.graphql.exceptions.NotImplementedException
import app.ehrenamtskarte.backend.graphql.exceptions.RegionNotActivatedForCardConfirmationMailException
import app.ehrenamtskarte.backend.graphql.exceptions.RegionNotFoundException
import app.ehrenamtskarte.backend.graphql.exceptions.UserEntitlementExpiredException
import app.ehrenamtskarte.backend.graphql.exceptions.UserEntitlementNotFoundException
import app.ehrenamtskarte.backend.shared.Matomo
import app.ehrenamtskarte.backend.shared.crypto.Argon2IdHasher
import app.ehrenamtskarte.backend.shared.exceptions.ForbiddenException
import app.ehrenamtskarte.backend.shared.mail.Mailer
import app.ehrenamtskarte.backend.shared.utils.todayInSystemTimeZone
import at.favre.lib.crypto.bcrypt.BCrypt
import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator
import com.expediagroup.graphql.generator.annotations.GraphQLDescription
import com.expediagroup.graphql.generator.annotations.GraphQLIgnore
import com.google.protobuf.ByteString
import extensionStartDayOrNull
import graphql.schema.DataFetchingEnvironment
import jakarta.servlet.http.HttpServletRequest
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.stereotype.Controller
import java.security.SecureRandom
import java.sql.Connection.TRANSACTION_REPEATABLE_READ
import javax.crypto.KeyGenerator
import kotlin.io.encoding.Base64

@Controller
class CardMutationController(
    private val backendConfiguration: BackendConfiguration,
    private val mailerService: Mailer,
    private val matomo: Matomo,
) {
    private val logger: Logger = LoggerFactory.getLogger(CardMutationController::class.java)

    private val activationSecretLength = 20

    private fun createDynamicActivationCode(
        cardInfo: Card.CardInfo,
        userId: Int? = null,
        entitlementId: Int? = null,
    ): DynamicActivationCodeResult {
        val secureRandom = SecureRandom.getInstanceStrong()
        val pepper = ByteArray(PEPPER_LENGTH)
        secureRandom.nextBytes(pepper)

        val rawActivationSecret = ByteArray(activationSecretLength)
        secureRandom.nextBytes(rawActivationSecret)

        val activationSecretHash = hashActivationSecret(rawActivationSecret)
        val hashedCardInfo = cardInfo.hash(pepper)
        val dynamicActivationCode = Card.DynamicActivationCode.newBuilder()
            .setInfo(cardInfo)
            .setPepper(ByteString.copyFrom(pepper))
            .setActivationSecret(ByteString.copyFrom(rawActivationSecret))
            .build()

        if (!QRCodeUtil.isContentLengthValid(dynamicActivationCode)) {
            throw InvalidQrCodeSize(Base64.encode(cardInfo.toByteArray()), CodeType.DYNAMIC)
        }

        if (!cardInfo.extensions.hasExtensionRegion()) {
            throw InvalidCardHashException()
        }

        CardRepository.insert(
            hashedCardInfo,
            activationSecretHash,
            expirationDay = if (cardInfo.hasExpirationDay()) cardInfo.expirationDay.toLong() else null,
            cardInfo.extensions.extensionRegion.regionId,
            userId,
            entitlementId,
            CodeType.DYNAMIC,
            cardInfo.extensions.extensionStartDayOrNull?.startDay?.toLong(),
        )

        return DynamicActivationCodeResult(
            cardInfoHashBase64 = Base64.encode(hashedCardInfo),
            codeBase64 = Base64.encode(dynamicActivationCode.toByteArray()),
        )
    }

    private fun createStaticVerificationCode(
        cardInfo: Card.CardInfo,
        userId: Int? = null,
        entitlementId: Int? = null,
    ): StaticVerificationCodeResult {
        val pepper = ByteArray(PEPPER_LENGTH)
        SecureRandom.getInstanceStrong().nextBytes(pepper)

        val hashedCardInfo = cardInfo.hash(pepper)
        val staticVerificationCode = Card.StaticVerificationCode.newBuilder()
            .setInfo(cardInfo)
            .setPepper(ByteString.copyFrom(pepper))
            .build()

        if (!QRCodeUtil.isContentLengthValid(staticVerificationCode)) {
            throw InvalidQrCodeSize(Base64.encode(cardInfo.toByteArray()), CodeType.STATIC)
        }

        CardRepository.insert(
            hashedCardInfo,
            null,
            expirationDay = if (cardInfo.hasExpirationDay()) cardInfo.expirationDay.toLong() else null,
            cardInfo.extensions.extensionRegion.regionId,
            userId,
            entitlementId,
            CodeType.STATIC,
            cardInfo.extensions.extensionStartDayOrNull?.startDay?.toLong(),
        )

        return StaticVerificationCodeResult(
            cardInfoHashBase64 = Base64.encode(hashedCardInfo),
            codeBase64 = Base64.encode(staticVerificationCode.toByteArray()),
        )
    }

    @GraphQLDescription("Creates a new digital entitlementcard from self-service portal")
    @MutationMapping
    fun createCardFromSelfService(
        @Argument project: String,
        @Argument encodedCardInfo: String,
        @Argument generateStaticCode: Boolean,
        @GraphQLIgnore @ContextValue remoteIp: String,
        @GraphQLIgnore @ContextValue request: HttpServletRequest,
        dfe: DataFetchingEnvironment,
    ): CardCreationResultModel {
        val projectConfig = backendConfiguration.getProjectConfig(project)

        if (!projectConfig.selfServiceEnabled) {
            throw NotImplementedException("Self-Service is not enabled in the project")
        }

        val cardInfo = parseEncodedCardInfo(encodedCardInfo)
        val user = KoblenzUser(
            cardInfo.extensions.extensionBirthday.birthday,
            cardInfo.extensions.extensionKoblenzReferenceNumber.referenceNumber,
        )
        val userHash = Argon2IdHasher.hashKoblenzUserData(user)

        val userEntitlements = transaction {
            UserEntitlementsRepository.findByUserHash(userHash.toByteArray())
        }
        if (userEntitlements == null) {
            // This logging is used for rate limiting
            // See https://git.tuerantuer.org/DF/salt/pulls/187
            logger.info("$remoteIp failed to create a new card")
            throw UserEntitlementNotFoundException()
        }
        if (userEntitlements.revoked || userEntitlements.endDate < todayInSystemTimeZone()) {
            throw UserEntitlementExpiredException()
        }

        val updatedCardInfo = enrichCardInfo(
            cardInfo,
            userEntitlements.endDate.toEpochDays().toInt(),
            userEntitlements.startDate.toEpochDays().toInt(),
            userEntitlements.regionId.value,
        )

        val activationCode = transaction {
            val revokedCount = CardRepository.revokeByEntitlementId(userEntitlements.id.value)
            if (revokedCount > 0) {
                logger.info(
                    "Revoked {} cards associated with the user entitlements {}",
                    revokedCount,
                    userEntitlements.id.value,
                )
            }
            CardCreationResultModel(
                createDynamicActivationCode(
                    updatedCardInfo,
                    entitlementId = userEntitlements.id.value,
                ),
                if (generateStaticCode) {
                    createStaticVerificationCode(
                        updatedCardInfo,
                        entitlementId = userEntitlements.id.value,
                    )
                } else {
                    null
                },
            )
        }

        matomo.trackCreateCards(
            projectConfig = projectConfig,
            request,
            dfe.field.name,
            userEntitlements.regionId.value,
            numberOfDynamicCards = 1,
            numberOfStaticCards = if (generateStaticCode) 1 else 0,
        )

        return activationCode
    }

    private fun enrichCardInfo(
        cardInfo: Card.CardInfo,
        expirationDay: Int,
        startDay: Int,
        regionId: Int,
    ): Card.CardInfo =
        cardInfo.toBuilder()
            .setExpirationDay(expirationDay)
            .setExtensions(
                cardInfo.extensions.toBuilder()
                    .setExtensionStartDay(
                        cardInfo.extensions.extensionStartDay.toBuilder()
                            .setStartDay(startDay)
                            .build(),
                    )
                    .setExtensionRegion(
                        cardInfo.extensions.extensionRegion.toBuilder()
                            .setRegionId(regionId)
                            .build(),
                    )
                    .build(),
            )
            .build()

    private fun parseEncodedCardInfo(encodedCardInfo: String): Card.CardInfo =
        try {
            Card.CardInfo.parseFrom(Base64.decode(encodedCardInfo))
        } catch (_: Throwable) {
            throw InvalidInputException("Failed to parse encodedCardInfo")
        }

    @GraphQLDescription("Creates a new digital entitlementcard and returns it")
    @MutationMapping
    fun createCardsByCardInfos(
        dfe: DataFetchingEnvironment,
        @Argument encodedCardInfos: List<String>,
        @Argument generateStaticCodes: Boolean,
        @Argument applicationIdToMarkAsProcessed: Int? = null,
        @GraphQLIgnore @ContextValue request: HttpServletRequest,
    ): List<CardCreationResultModel> {
        val authContext = dfe.requireAuthContext()
        val projectConfig = backendConfiguration.getProjectConfig(authContext.project)

        val activationCodes = transaction {
            val applicationToMarkAsProcessed = applicationIdToMarkAsProcessed?.let { applicationId ->
                val application = ApplicationEntity.findById(applicationId)
                    ?: throw InvalidInputException("Application not found")

                if (!authContext.admin.mayUpdateApplicationsInRegion(application.regionId.value)) {
                    throw ForbiddenException()
                }
                application
            }

            encodedCardInfos.map { encodedCardInfo ->
                val cardInfo = parseEncodedCardInfo(encodedCardInfo)

                if (!authContext.admin.mayCreateCardInRegion(cardInfo.extensions.extensionRegion.regionId)) {
                    throw ForbiddenException()
                } else {
                    CardCreationResultModel(
                        dynamicActivationCode = createDynamicActivationCode(
                            cardInfo,
                            userId = authContext.adminId,
                        ),
                        staticVerificationCode = if (generateStaticCodes) {
                            createStaticVerificationCode(cardInfo, userId = authContext.adminId)
                        } else {
                            null
                        },
                    )
                }
            }.also {
                applicationToMarkAsProcessed?.status = ApplicationEntity.Status.ApprovedCardCreated
            }
        }

        val regionId = authContext.admin.regionId?.value

        if (regionId != null) {
            matomo.trackCreateCards(
                projectConfig = projectConfig,
                request,
                dfe.field.name,
                regionId,
                numberOfDynamicCards = encodedCardInfos.size,
                numberOfStaticCards = if (generateStaticCodes) encodedCardInfos.size else 0,
            )
        }

        return activationCodes
    }

    @GraphQLDescription("Activate a dynamic entitlement card")
    @MutationMapping
    fun activateCard(
        @Argument project: String,
        @Argument cardInfoHashBase64: String,
        @Argument activationSecretBase64: String,
        @Argument overwrite: Boolean,
        @GraphQLIgnore @ContextValue remoteIp: String,
        @GraphQLIgnore @ContextValue request: HttpServletRequest,
        dfe: DataFetchingEnvironment,
    ): CardActivationResultModel {
        val projectConfig = backendConfiguration.getProjectConfig(project)
        val cardHash = Base64.decode(cardInfoHashBase64)
        val rawActivationSecret = Base64.decode(activationSecretBase64)

        // Avoid race conditions when activating a card.
        val (cardEntity, activationResult) = transaction(transactionIsolation = TRANSACTION_REPEATABLE_READ) {
            this.maxAttempts = 1

            val cardEntity = CardRepository.findByHash(project, cardHash)
            val activationSecretHash = cardEntity?.activationSecretHash

            when {
                cardEntity == null || activationSecretHash == null -> {
                    logger.info(
                        "$remoteIp failed to activate card, card not found with cardHash:$cardInfoHashBase64",
                    )
                    Pair(cardEntity, CardActivationResultModel(ActivationState.not_found))
                }

                !verifyActivationSecret(rawActivationSecret, activationSecretHash) -> {
                    logger.info(
                        "$remoteIp failed to activate card with id:${cardEntity.id} and overwrite: $overwrite",
                    )
                    Pair(cardEntity, CardActivationResultModel(ActivationState.wrong_secret))
                }

                CardVerifier.isExpired(cardEntity.expirationDay, projectConfig.timezone) -> {
                    logger.info(
                        "$remoteIp failed to activate card with id:${cardEntity.id} and overwrite: " +
                            "$overwrite because card is expired",
                    )
                    Pair(cardEntity, CardActivationResultModel(ActivationState.expired))
                }

                cardEntity.revoked -> {
                    logger.info(
                        "$remoteIp failed to activate card with id:${cardEntity.id} and overwrite: " +
                            "$overwrite because card is revoked",
                    )
                    Pair(cardEntity, CardActivationResultModel(ActivationState.revoked))
                }

                !overwrite && cardEntity.totpSecret != null -> {
                    logger.info(
                        "Card with id:${cardEntity.id} did not overwrite card from $remoteIp",
                    )
                    Pair(cardEntity, CardActivationResultModel(ActivationState.did_not_overwrite_existing))
                }

                else -> {
                    val totpSecret = generateTotpSecret()
                    val encodedTotpSecret = Base64.encode(totpSecret)

                    CardRepository.activate(cardEntity, totpSecret)

                    logger.info(
                        "Card with id:${cardEntity.id} and overwrite: $overwrite was activated from $remoteIp",
                    )
                    Pair(cardEntity, CardActivationResultModel(ActivationState.success, encodedTotpSecret))
                }
            }
        }

        matomo.trackActivation(
            projectConfig = projectConfig,
            request = request,
            query = dfe.field.name,
            cardEntity = cardEntity,
            cardActivationState = activationResult.activationState,
        )

        return activationResult
    }

    @GraphQLDescription("Deletes a batch of cards (that have not yet been activated)")
    @MutationMapping
    fun deleteInactiveCards(
        @Argument regionId: Int,
        @Argument cardInfoHashBase64List: List<String>,
        dfe: DataFetchingEnvironment,
    ): Boolean {
        val authContext = dfe.requireAuthContext()
        val cardInfoHashList = cardInfoHashBase64List.map { Base64.decode(it) }

        transaction {
            if (!authContext.admin.mayDeleteCardInRegion(regionId)) {
                throw ForbiddenException()
            }
            CardRepository.deleteInactiveCardsByHash(regionId, cardInfoHashList)
        }
        return true
    }

    @GraphQLDescription(
        "Send confirmation mails to users when card creation was successful",
    )
    @MutationMapping
    fun sendCardCreationConfirmationMails(
        @Argument regionId: Int,
        @Argument notifications: List<CardCreationConfirmationMailInput>,
        dfe: DataFetchingEnvironment,
    ): CardCreationConfirmationMailResult {
        val authContext = dfe.requireAuthContext()
        val projectConfig = backendConfiguration.getProjectConfig(authContext.project)

        if (!authContext.admin.maySendMailsInRegion(regionId)) {
            throw ForbiddenException()
        }

        val region = transaction { RegionEntity.findById(regionId) } ?: throw RegionNotFoundException()
        if (!region.activatedForCardConfirmationMail) {
            throw RegionNotActivatedForCardConfirmationMailException()
        }

        val failedRecipients = notifications.mapNotNull { notification ->
            try {
                mailerService.sendCardCreationConfirmationMail(
                    projectConfig,
                    notification,
                    region.activeContactInformation,
                )
                null
            } catch (_: MailNotSentException) {
                notification.recipientAddress
            }
        }

        val successCount = notifications.size - failedRecipients.size

        return CardCreationConfirmationMailResult(successCount, failedRecipients)
    }
}

private const val cost = 10

fun hashActivationSecret(rawActivationSecret: ByteArray): ByteArray =
    BCrypt.withDefaults().hash(cost, rawActivationSecret)

/**
 * https://tools.ietf.org/html/rfc6238#section-3 - R3 (TOTP uses HOTP)
 * https://tools.ietf.org/html/rfc4226#section-4 - R6 (How long should a shared secret be? -> 160bit)
 * https://tools.ietf.org/html/rfc4226#section-7.5 - Random Generation
 */
private fun generateTotpSecret(): ByteArray =
    KeyGenerator.getInstance(TimeBasedOneTimePasswordGenerator.TOTP_ALGORITHM_HMAC_SHA256).run {
        init(TOTP_SECRET_LENGTH * 8)
        generateKey().encoded
    }

private fun verifyActivationSecret(rawActivationSecret: ByteArray, activationSecretHash: ByteArray): Boolean =
    BCrypt.verifyer().verify(rawActivationSecret, activationSecretHash).verified
