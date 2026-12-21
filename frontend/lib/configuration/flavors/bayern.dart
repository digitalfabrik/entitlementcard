import 'package:ehrenamtskarte/configuration/flavors.dart';
import 'package:ehrenamtskarte/configuration/flavors/texts/bayern.dart' as texts;

class FlavorBayern extends FlavorConfig {
  FlavorBayern({required super.environment}) : super();

  @override
  String? get applicationQueryKeyBirthday => null;

  @override
  String? get applicationQueryKeyName => null;

  @override
  String? get applicationQueryKeyReferenceNumber => null;

  @override
  List<String> get appLocales => const ['de'];

  @override
  String get baseAppName => 'Ehrenamt';

  @override
  CardBranding get cardBranding => const CardBranding(
    headerTextColor: '#008dc9',
    headerColor: '#F5F5FFF5',
    headerTitleLeft: '',
    headerTitleRight: 'Freistaat Bayern',
    headerTextFontSize: 8,
    headerLogo: 'assets/bayern/header-logo.png',
    headerLogoPadding: 4,
    headerLogoWidth: 60,
    headerLogoExtraScale: 1,
    headerContainerPadding: CardPadding(top: 0, right: 4, bottom: 0, left: 8),
    bodyContainerPadding: CardPadding(top: 8, right: 8, bottom: 8, left: 8),
    bodyLogo: 'assets/bayern/body-logo.png',
    bodyLogoPosition: 'center',
    bodyLogoWidth: 125,
    bodyLabel: 'Bayerische Ehrenamtskarte',
    bodyTextColor: '#172c82',
    bodyBackgroundImage: false,
    bodyBackgroundImageUrl: '',
    colorStandard: '#cfeaff',
    colorPremium: '#cab374',
    boxDecorationRadius: 1,
  );

  @override
  int get cardMaxAmount => 1;

  @override
  String get disclaimerText => texts.disclaimerText;

  @override
  FeatureFlags get featureFlags => const FeatureFlags(favorites: false);

  @override
  List<String> get introSlidesImages => const [
    'assets/bayern/icon.png',
    'assets/bayern/intro_slides/apply_for_eak.png',
    'assets/bayern/intro_slides/map_zoom.jpeg',
    'assets/bayern/intro_slides/search_with_location.png',
  ];

  @override
  String get label => 'bayern';

  @override
  String? get localeOverridePath => null;

  @override
  MapAttribution get mapAttribution => const MapAttribution(text: 'LBE Bayern', url: 'https://www.lbe.bayern.de/');

  @override
  MapConfig get mapConfig => const MapConfig(initialLatitude: 48.949444, initialLongitude: 11.395, initialZoomLevel: 6);

  @override
  String get projectIcon => 'assets/bayern/icon.png';

  @override
  String get publisherAddress =>
      'Bayerisches Staatsministerium\n'
      'für Familie, Arbeit und Soziales\n'
      'Winzererstraße 9\n'
      '80797 München';

  @override
  String get publisherText => texts.publisherText;

  @override
  List<int> get storeCategories => const [0, 1, 2, 3, 4, 5, 6, 7, 8, 9];

  @override
  ThemeConfig get theme => const ThemeConfig(primaryLight: '#8377A9', primaryDark: '#8377A9', fontFamily: 'Roboto');

  @override
  String backendUrlByEnvironment(Environment environment) => switch (environment) {
    Environment.dev => 'http://localhost:8000',
    Environment.staging => 'https://api.staging.entitlementcard.app',
    Environment.production => 'https://api.entitlementcard.app',
  };

  @override
  String cardApplicationUrlByEnvironment(Environment environment) =>
      '${publicUiBaseUrlByEnvironment(environment)}/beantragen';

  @override
  String mapStyleUrlByEnvironment(Environment environment) =>
      '${backendUrlByEnvironment(environment)}/project/bayern.ehrenamtskarte.app/map';

  @override
  String projectIdByEnvironment(Environment environment) => switch (environment) {
    Environment.dev => 'bayern.ehrenamtskarte.app',
    Environment.staging => 'staging.bayern.ehrenamtskarte.app',
    Environment.production => 'bayern.ehrenamtskarte.app',
  };

  @override
  String publicUiBaseUrlByEnvironment(Environment environment) => switch (environment) {
    Environment.dev => 'http://localhost:3000',
    Environment.staging => 'https://staging.bayern.ehrenamtskarte.app',
    Environment.production => 'https://bayern.ehrenamtskarte.app',
  };
}
