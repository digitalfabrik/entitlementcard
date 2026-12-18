import 'package:ehrenamtskarte/configuration/flavors.dart';
import 'package:ehrenamtskarte/identification/id_card/card_header_logo.dart';
import 'package:ehrenamtskarte/identification/id_card/id_card.dart';
import 'package:ehrenamtskarte/identification/util/card_info_utils.dart';
import 'package:ehrenamtskarte/proto/card.pb.dart';
import 'package:ehrenamtskarte/util/color_utils.dart';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';

import 'package:ehrenamtskarte/l10n/translations.g.dart';

Color standardCardColor = getColorFromHex(flavorConfig.cardBranding.colorStandard);
Color premiumCardColor = getColorFromHex(flavorConfig.cardBranding.colorPremium);
Color textColor = getColorFromHex(flavorConfig.cardBranding.bodyTextColor);
Color headerColor = getColorFromHex(flavorConfig.cardBranding.headerColor);
String headerLogo = flavorConfig.cardBranding.headerLogo;
String bodyLogo = flavorConfig.cardBranding.bodyLogo;
String bodyLabel = flavorConfig.cardBranding.bodyLabel;

class PaddingStyle {
  final double left;
  final double right;
  final double top;
  final double bottom;

  PaddingStyle(this.left, this.right, this.top, this.bottom);
}

PaddingStyle paddingBody = PaddingStyle(
  flavorConfig.cardBranding.bodyContainerPadding.left.toDouble(),
  flavorConfig.cardBranding.bodyContainerPadding.right.toDouble(),
  flavorConfig.cardBranding.bodyContainerPadding.top.toDouble(),
  flavorConfig.cardBranding.bodyContainerPadding.bottom.toDouble(),
);

PaddingStyle paddingHeader = PaddingStyle(
  flavorConfig.cardBranding.headerContainerPadding.left.toDouble(),
  flavorConfig.cardBranding.headerContainerPadding.right.toDouble(),
  flavorConfig.cardBranding.headerContainerPadding.top.toDouble(),
  flavorConfig.cardBranding.headerContainerPadding.bottom.toDouble(),
);

class CardContent extends StatelessWidget {
  final CardInfo cardInfo;
  final Region? region;
  final bool isExpired;
  final bool isNotYetValid;

  const CardContent({
    super.key,
    required this.cardInfo,
    this.region,
    required this.isExpired,
    required this.isNotYetValid,
  });

  String _getFormattedExpirationDate(BuildContext context) {
    final expirationDay = cardInfo.hasExpirationDay() ? cardInfo.expirationDay : null;
    return expirationDay != null
        ? DateFormat('dd.MM.yyyy').format(DateTime.fromMillisecondsSinceEpoch(0).add(Duration(days: expirationDay)))
        : t.identification.unlimited;
  }

  String? get _passId {
    return cardInfo.extensions.hasExtensionNuernbergPassId()
        ? cardInfo.extensions.extensionNuernbergPassId.passId.toString()
        : null;
  }

  String? get _formattedStartDate {
    final startDay = cardInfo.extensions.hasExtensionStartDay() ? cardInfo.extensions.extensionStartDay.startDay : null;
    return startDay != null
        ? DateFormat('dd.MM.yyyy').format(DateTime.fromMillisecondsSinceEpoch(0).add(Duration(days: startDay)))
        : null;
  }

  String _getCardValidityDate(BuildContext context, String? startDate, String expirationDate) {
    final t = context.t;
    return startDate != null
        ? t.identification.validFromUntil(startDate: startDate, expirationDate: expirationDate)
        : t.identification.validUntil(expirationDate: expirationDate);
  }

  @override
  Widget build(BuildContext context) {
    final cardColor = cardInfo.extensions.extensionBavariaCardType.cardType == BavariaCardType.GOLD
        ? premiumCardColor
        : standardCardColor;
    final formattedBirthday = getFormattedBirthday(cardInfo);
    final passId = _passId;
    final startDate = _formattedStartDate;
    return LayoutBuilder(
      builder: (context, constraints) {
        final theme = Theme.of(context);
        final scaleFactor = constraints.maxWidth / 300;
        final bodyTextStyle = theme.textTheme.bodyMedium?.apply(fontSizeFactor: scaleFactor, color: textColor);
        final currentRegion = region;
        final headerLeftTitle = flavorConfig.cardBranding.headerTitleLeft.isEmpty && currentRegion != null
            ? '${currentRegion.prefix} ${currentRegion.name}'
            : flavorConfig.cardBranding.headerTitleLeft;
        return Column(
          mainAxisAlignment: MainAxisAlignment.start,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            // Header
            ColoredBox(
              color: headerColor,
              child: Padding(
                padding: EdgeInsets.only(
                  left: paddingHeader.left * scaleFactor,
                  right: paddingHeader.right * scaleFactor,
                  top: paddingHeader.top * scaleFactor,
                  bottom: paddingHeader.bottom * scaleFactor,
                ),
                child: SizedBox(
                  height: 50 * scaleFactor,
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Flexible(
                        child: CardHeaderLogo(
                          title: headerLeftTitle,
                          scaleFactor: scaleFactor,
                          alignment: CrossAxisAlignment.start,
                        ),
                      ),
                      Flexible(
                        child: CardHeaderLogo(
                          title: flavorConfig.cardBranding.headerTitleRight,
                          scaleFactor: scaleFactor / flavorConfig.cardBranding.headerLogoExtraScale,
                          logo: Image(
                            image: AssetImage(flavorConfig.cardBranding.headerLogo),
                            width: flavorConfig.cardBranding.headerLogoWidth * scaleFactor,
                            fit: BoxFit.contain,
                          ),
                          alignment: CrossAxisAlignment.end,
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
            // Body
            Flexible(
              child: DecoratedBox(
                decoration: BoxDecoration(
                  image: flavorConfig.cardBranding.bodyBackgroundImage
                      ? DecorationImage(
                          image: AssetImage(flavorConfig.cardBranding.bodyBackgroundImageUrl),
                          fit: BoxFit.fill,
                        )
                      : null,
                  gradient: RadialGradient(
                    colors: [cardColor.withAlpha(100), cardColor],
                    radius: flavorConfig.cardBranding.boxDecorationRadius.toDouble(),
                  ),
                ),
                child: Padding(
                  padding: EdgeInsets.only(
                    left: paddingBody.left * scaleFactor,
                    right: paddingBody.right * scaleFactor,
                    bottom: paddingBody.bottom * scaleFactor,
                    top: paddingBody.top * scaleFactor,
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      AspectRatio(
                        aspectRatio: 6 / 1.5,
                        child: Align(
                          alignment: flavorConfig.cardBranding.bodyLogoPosition == 'center'
                              ? Alignment.center
                              : Alignment.centerRight,
                          child: Image(
                            image: AssetImage(flavorConfig.cardBranding.bodyLogo),
                            width: flavorConfig.cardBranding.bodyLogoWidth * scaleFactor,
                          ),
                        ),
                      ),
                      Flexible(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.stretch,
                          mainAxisAlignment: MainAxisAlignment.end,
                          children: [
                            FittedBox(
                              fit: BoxFit.scaleDown,
                              alignment: Alignment.topLeft,
                              child: Text(cardInfo.fullName, style: bodyTextStyle, textAlign: TextAlign.start),
                            ),
                            Padding(
                              padding: const EdgeInsets.only(top: 3.0),
                              child: Row(
                                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                children: [
                                  if (formattedBirthday != null)
                                    Text(formattedBirthday, style: bodyTextStyle, textAlign: TextAlign.start),
                                  if (passId != null) Text(passId, style: bodyTextStyle, textAlign: TextAlign.end),
                                ],
                              ),
                            ),
                            Padding(
                              padding: const EdgeInsets.only(top: 3.0),
                              child: Text(
                                _getCardValidityDate(context, startDate, _getFormattedExpirationDate(context)),
                                style: theme.textTheme.bodyMedium?.apply(
                                  fontSizeFactor: scaleFactor,
                                  color: isExpired || isNotYetValid ? theme.colorScheme.error : textColor,
                                ),
                                textAlign: TextAlign.start,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ],
        );
      },
    );
  }
}
