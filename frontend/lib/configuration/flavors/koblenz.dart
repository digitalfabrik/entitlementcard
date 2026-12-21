import 'package:ehrenamtskarte/configuration/flavors.dart';
import 'package:ehrenamtskarte/configuration/flavors/texts/koblenz.dart' as texts;

class FlavorKoblenz extends FlavorConfig {
  FlavorKoblenz({required super.environment}) : super();

  @override
  String? get applicationQueryKeyBirthday => 'Geburtsdatum';

  @override
  String? get applicationQueryKeyName => 'Name';

  @override
  String? get applicationQueryKeyReferenceNumber => 'Referenznummer';

  @override
  List<String> get appLocales => const ['de'];

  @override
  String get baseAppName => 'KoblenzPass';

  @override
  CardBranding get cardBranding => const CardBranding(
    headerTextColor: '#000000',
    headerTextFontSize: 8,
    headerColor: '#ffffff',
    headerTitleLeft: 'Der KoblenzPass ist nur in Verbindung mit einem Ausweisdokument gültig.',
    headerTitleRight: '',
    headerLogo: 'assets/koblenz/header-logo.png',
    headerLogoPadding: 6,
    headerLogoWidth: 60,
    headerLogoExtraScale: 1.5,
    headerContainerPadding: CardPadding(top: 0, right: 18, bottom: 0, left: 10),
    bodyContainerPadding: CardPadding(top: 0, right: 20, bottom: 6, left: 18),
    bodyLogo: 'assets/koblenz/icon.png',
    bodyLogoPosition: 'right',
    bodyLogoWidth: 70,
    bodyLabel: 'KoblenzPass',
    bodyTextColor: '#000000',
    bodyBackgroundImage: false,
    bodyBackgroundImageUrl: '',
    colorStandard: '#ffffff',
    colorPremium: '#ffffff',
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
    'assets/koblenz/icon.png',
    'assets/koblenz/intro_slides/apply_for_sozialpass.png',
    'assets/koblenz/intro_slides/map_zoom.png',
    'assets/koblenz/intro_slides/search_with_location.png',
  ];

  @override
  String get label => 'koblenz';

  @override
  String? get localeOverridePath => 'assets/koblenz/l10n';

  @override
  MapAttribution get mapAttribution => const MapAttribution(text: 'Stadt Koblenz', url: 'https://koblenz.de/');

  @override
  MapConfig get mapConfig =>
      const MapConfig(initialLatitude: 50.3575886, initialLongitude: 7.5846829, initialZoomLevel: 10);

  @override
  String get projectIcon => 'assets/koblenz/icon.png';

  @override
  String get publisherAddress => 'Stadt Koblenz\nWilli-Hörter-Platz 1\n56068 Koblenz';

  @override
  String get publisherText => texts.publisherText;

  @override
  List<int> get storeCategories => const [9, 10, 11, 12, 13, 14, 15, 16, 17, 18];

  @override
  ThemeConfig get theme =>
      const ThemeConfig(primaryLight: '#d10074', primaryDark: '#ff68bc', fontFamily: 'TexGyreHeroes');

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
      '${backendUrlByEnvironment(environment)}/project/koblenz.sozialpass.app/map';

  @override
  String projectIdByEnvironment(Environment environment) => switch (environment) {
    Environment.dev => 'koblenz.sozialpass.app',
    Environment.staging => 'staging.koblenz.sozialpass.app',
    Environment.production => 'koblenz.sozialpass.app',
  };

  @override
  String publicUiBaseUrlByEnvironment(Environment environment) => switch (environment) {
    Environment.dev => 'http://localhost:3000',
    Environment.staging => 'https://staging.koblenz.sozialpass.app',
    Environment.production => 'https://koblenz.sozialpass.app',
  };
}
