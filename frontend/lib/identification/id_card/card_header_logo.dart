import 'package:ehrenamtskarte/configuration/flavors.dart';
import 'package:ehrenamtskarte/util/color_utils.dart';
import 'package:flutter/material.dart';

Color textColor = getColorFromHex(flavorConfig.cardBranding.headerTextColor);
int fontSize = flavorConfig.cardBranding.headerTextFontSize;
double logoPadding = flavorConfig.cardBranding.headerLogoPadding.toDouble();

class CardHeaderLogo extends StatelessWidget {
  final String title;
  final Image? logo;
  final double scaleFactor;
  final CrossAxisAlignment alignment;

  const CardHeaderLogo({super.key, required this.title, this.logo, required this.scaleFactor, required this.alignment});

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: EdgeInsets.all(logoPadding * scaleFactor),
      child: Column(
        crossAxisAlignment: alignment,
        children: [
          Flexible(child: logo ?? Container()),
          Text(
            title,
            maxLines: 3,
            style: TextStyle(
              fontSize: fontSize * scaleFactor,
              color: textColor,
              fontFamily: flavorConfig.theme.fontFamily,
            ),
            textAlign: TextAlign.start,
          ),
        ],
      ),
    );
  }
}
