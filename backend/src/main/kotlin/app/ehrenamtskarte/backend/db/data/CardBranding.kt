package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class CardBranding

/**
 * Card branding config
 *
 * Originally `build-config:CommonBuildConfigType.cardBranding`
 *
 * TODO Flesh out the fields, we should probably ditch a few here.
 */
@Serializable
@SerialName("CardBranding00")
class CardBranding00(
    // headerTextColor: string
    // headerColor: string
    // headerTitleLeft: string
    // headerTitleRight: string
    // headerLogo: string
    // headerLogoExtraScale: number
    // headerLogoPadding: number
    // headerContainerPadding: {
    //     top: number
    //     left: number
    //     bottom: number
    //     right: number
    // }
    // headerTextFontSize: number
    // headerLogoWidth: number
    // bodyTextColor: string
    // colorPremium: string
    // colorStandard: string
    // bodyContainerPadding: {
    //     top: number
    //     left: number
    //     bottom: number
    //     right: number
    // }
    // bodyLogo: string
    // bodyLogoPosition: string
    // bodyLogoWidth: number
    // bodyLabel: string
    // bodyBackgroundImage: boolean
    // bodyBackgroundImageUrl: string
    // boxDecorationRadius: number
)
