import 'package:ehrenamtskarte/configuration/flavors/bayern.dart';
import 'package:ehrenamtskarte/configuration/flavors/koblenz.dart';
import 'package:ehrenamtskarte/configuration/flavors/nuernberg.dart';
import 'package:ehrenamtskarte/configuration/settings_model.dart';
import 'package:flutter/services.dart';
import 'package:flutter/widgets.dart';
import 'package:provider/provider.dart';

const _isBayern = appFlavor == 'bayernDev' || appFlavor == 'bayernStaging' || appFlavor == 'bayernProduction';
const _isNuernberg =
    appFlavor == 'nuernbergDev' || appFlavor == 'nuernbergStaging' || appFlavor == 'nuernbergProduction';
const _isKoblenz = appFlavor == 'koblenzDev' || appFlavor == 'koblenzStaging' || appFlavor == 'koblenzProduction';

const Environment _environment = appFlavor == 'bayernDev' || appFlavor == 'nuernbergDev' || appFlavor == 'koblenzDev'
    ? Environment.dev
    : appFlavor == 'bayernStaging' || appFlavor == 'nuernbergStaging' || appFlavor == 'koblenzStaging'
    ? Environment.staging
    : Environment.production;

/// Returns the flavor config based on the current build.
///
/// Only uses constant conditions (instead of e.g. a `switch`), so the AOT compiler removes the configs of the other
/// projects from release builds.
final FlavorConfig flavorConfig = _isBayern
    ? FlavorBayern(environment: _environment)
    : _isNuernberg
    ? FlavorNuernberg(environment: _environment)
    : _isKoblenz
    ? FlavorKoblenz(environment: _environment)
    : throw ArgumentError.value(appFlavor, 'appFlavor', 'Unknown flavor');

/// For production builds, we enable a setting to switch to staging.
///
/// Returns the effective environment based on actual build flavor and settings.
Environment effectiveEnvironment(BuildContext context) {
  final stagingOverride = Provider.of<SettingsModel>(context, listen: false).enableStaging;

  return flavorConfig.environment == Environment.production && stagingOverride
      ? Environment.staging
      : flavorConfig.environment;
}

/// Look of the digital card.
class CardBranding {
  final String headerTextColor;
  final String headerColor;
  final String headerTitleLeft;
  final String headerTitleRight;
  final String headerLogo;
  final double headerLogoExtraScale;
  final int headerLogoPadding;
  final CardPadding headerContainerPadding;
  final int headerTextFontSize;
  final int headerLogoWidth;
  final String bodyTextColor;
  final String colorPremium;
  final String colorStandard;
  final CardPadding bodyContainerPadding;
  final String bodyLogo;

  /// Either `center` or `right`.
  final String bodyLogoPosition;
  final int bodyLogoWidth;
  final String bodyLabel;
  final bool bodyBackgroundImage;
  final String bodyBackgroundImageUrl;
  final int boxDecorationRadius;

  const CardBranding({
    required this.headerTextColor,
    required this.headerColor,
    required this.headerTitleLeft,
    required this.headerTitleRight,
    required this.headerLogo,
    required this.headerLogoExtraScale,
    required this.headerLogoPadding,
    required this.headerContainerPadding,
    required this.headerTextFontSize,
    required this.headerLogoWidth,
    required this.bodyTextColor,
    required this.colorPremium,
    required this.colorStandard,
    required this.bodyContainerPadding,
    required this.bodyLogo,
    required this.bodyLogoPosition,
    required this.bodyLogoWidth,
    required this.bodyLabel,
    required this.bodyBackgroundImage,
    required this.bodyBackgroundImageUrl,
    required this.boxDecorationRadius,
  });
}

/// Padding (in logical pixels, before scaling) of a container on the card.
class CardPadding {
  final int top;
  final int left;
  final int bottom;
  final int right;

  const CardPadding({required this.top, required this.left, required this.bottom, required this.right});
}

/// Second flavor dimension `environment`: The deployment environment the app is built for.
enum Environment { dev, staging, production }

class FeatureFlags {
  final bool favorites;

  const FeatureFlags({required this.favorites});
}

abstract class FlavorConfig {
  final Environment environment;

  abstract final String label;

  /// IDs of the store categories offered in the app.
  abstract final List<int> storeCategories;
  abstract final ThemeConfig theme;

  abstract final MapAttribution mapAttribution;

  abstract final List<String> appLocales;

  /// Asset directory containing project specific translation overrides, if any.
  abstract final String? localeOverridePath;
  abstract final CardBranding cardBranding;
  abstract final String projectIcon;

  /// Exactly four images, one for each intro slide.
  abstract final List<String> introSlidesImages;
  abstract final FeatureFlags featureFlags;

  /// The app name without environment suffix, see [appName].
  abstract final String baseAppName;

  abstract final MapConfig mapConfig;

  /// Query parameter keys to prefill the application form when extending a card.
  ///
  /// The parameters are only added, if all three keys are set.
  abstract final String? applicationQueryKeyName;
  abstract final String? applicationQueryKeyBirthday;
  abstract final String? applicationQueryKeyReferenceNumber;

  abstract final String publisherAddress;

  /// HTML text of the imprint.
  abstract final String publisherText;

  /// HTML text of the disclaimer.
  abstract final String disclaimerText;

  /// Maximum number of cards that can be stored in the app.
  abstract final int cardMaxAmount;

  const FlavorConfig({required this.environment});

  /// The app name of this flavor, e.g. `Ehrenamt` (production) or `Ehrenamt DEV`.
  String get appName => switch (environment) {
    Environment.dev => '$baseAppName DEV',
    Environment.staging => '$baseAppName STAGING',
    Environment.production => baseAppName,
  };

  /// The flavor name, e.g. `bayernDev`.
  String get name => '$label${environment.name[0].toUpperCase()}${environment.name.substring(1)}';

  String backendUrlByEnvironment(Environment environment);

  /// The URL where new applications can be submitted.
  String cardApplicationUrlByEnvironment(Environment environment);

  String dataPrivacyPolicyUrlByEnvironment(Environment environment) =>
      '${flavorConfig.publicUiBaseUrlByEnvironment(environment)}/data-privacy-policy';

  /// The map style URL the map component loads.
  String mapStyleUrlByEnvironment(Environment environment);

  /// A generic project ID. Also used as hostname and file name in various places.
  String projectIdByEnvironment(Environment environment);

  String publicUiBaseUrlByEnvironment(Environment environment);

  @override
  String toString() => 'FlavorConfig($name)';
}

/// Attribution of the map data shown in the map attribution dialog.
class MapAttribution {
  final String text;
  final String url;

  const MapAttribution({required this.text, required this.url});
}

/// Initial map position, showing the whole project area.
class MapConfig {
  final double initialLatitude;
  final double initialLongitude;
  final double initialZoomLevel;

  const MapConfig({required this.initialLatitude, required this.initialLongitude, required this.initialZoomLevel});
}

/// Colors and font of the app theme.
class ThemeConfig {
  /// Primary color (hex) used in light mode.
  final String primaryLight;

  /// Primary color (hex) used in dark mode.
  final String primaryDark;
  final String fontFamily;

  const ThemeConfig({required this.primaryLight, required this.primaryDark, required this.fontFamily});
}
