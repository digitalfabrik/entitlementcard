import 'package:ehrenamtskarte/configuration/flavors.dart';
import 'package:ehrenamtskarte/configuration/flavors/texts/nuernberg.dart' as texts;

class FlavorNuernberg extends FlavorConfig {
  FlavorNuernberg({required super.environment}) : super();

  @override
  String? get applicationQueryKeyBirthday => null;

  @override
  String? get applicationQueryKeyName => null;

  @override
  String? get applicationQueryKeyReferenceNumber => null;

  @override
  List<String> get appLocales => const ['de', 'en'];

  @override
  String get baseAppName => 'Nürnberg-Pass';

  @override
  CardBranding get cardBranding => const CardBranding(
    headerTextColor: '#000000',
    headerTextFontSize: 9,
    headerColor: '#F9B787',
    headerTitleLeft: 'Amt für Existenzsicherung\nund soziale Integration -\nSozialamt',
    headerTitleRight: '',
    headerLogo: 'assets/nuernberg/header-logo.png',
    headerLogoPadding: 0,
    headerLogoWidth: 60,
    headerLogoExtraScale: 1,
    headerContainerPadding: CardPadding(top: 0, right: 24, bottom: 0, left: 16),
    bodyContainerPadding: CardPadding(top: 0, right: 24, bottom: 6, left: 16),
    bodyLogo: 'assets/nuernberg/body-logo.png',
    bodyLogoPosition: 'right',
    bodyLogoWidth: 60,
    bodyLabel: 'Nürnberg-Pass',
    bodyTextColor: '#000000',
    bodyBackgroundImage: true,
    bodyBackgroundImageUrl: 'assets/nuernberg/background.png',
    colorStandard: '#F9B787',
    colorPremium: '#F9B787',
    boxDecorationRadius: 0,
  );

  @override
  int get cardMaxAmount => 5;

  @override
  String get disclaimerText => texts.disclaimerText;

  @override
  FeatureFlags get featureFlags => const FeatureFlags(favorites: false);

  @override
  List<String> get introSlidesImages => const [
    'assets/nuernberg/body-logo.png',
    'assets/nuernberg/intro_slides/apply_for_sozialpass.png',
    'assets/nuernberg/intro_slides/map_zoom.png',
    'assets/nuernberg/intro_slides/search_with_location.png',
  ];

  @override
  String get label => 'nuernberg';

  @override
  String? get localeOverridePath => 'assets/nuernberg/l10n';

  @override
  MapAttribution get mapAttribution => const MapAttribution(text: 'Stadt Nürnberg', url: 'https://nuernberg.de');

  @override
  MapConfig get mapConfig =>
      const MapConfig(initialLatitude: 49.460983, initialLongitude: 11.061859, initialZoomLevel: 10);

  @override
  String get projectIcon => 'assets/nuernberg/body-logo.png';

  @override
  String get publisherAddress =>
      'Stadt Nürnberg\n'
      'Amt für Existenzsicherung\n'
      'und soziale Integration - Sozialamt\n'
      'Dietzstraße 4\n'
      '90443 Nürnberg';

  @override
  String get publisherText => texts.publisherText;

  @override
  List<int> get storeCategories => const [9, 10, 11, 12, 13, 14, 15, 16, 17, 18];

  @override
  ThemeConfig get theme => const ThemeConfig(primaryLight: '#D88C51', primaryDark: '#F9B787', fontFamily: 'Roboto');

  @override
  String backendUrlByEnvironment(Environment environment) => switch (environment) {
    Environment.dev => 'http://localhost:8000',
    Environment.staging => 'https://api.staging.entitlementcard.app',
    Environment.production => 'https://api.entitlementcard.app',
  };

  @override
  String cardApplicationUrlByEnvironment(Environment environment) => 'https://beantragen.nuernberg.sozialpass.app';

  @override
  String mapStyleUrlByEnvironment(Environment environment) =>
      '${backendUrlByEnvironment(environment)}/project/nuernberg.sozialpass.app/map';

  @override
  String projectIdByEnvironment(Environment environment) => switch (environment) {
    Environment.dev => 'nuernberg.sozialpass.app',
    Environment.staging => 'staging.nuernberg.sozialpass.app',
    Environment.production => 'nuernberg.sozialpass.app',
  };

  @override
  String publicUiBaseUrlByEnvironment(Environment environment) => switch (environment) {
    Environment.dev => 'http://localhost:3000',
    Environment.staging => 'https://staging.nuernberg.sozialpass.app',
    Environment.production => 'https://nuernberg.sozialpass.app',
  };
}
