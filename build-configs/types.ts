export type BuildConfigType = {
  common: CommonBuildConfigType
  android: AndroidBuildConfigType
  ios: iOSBuildConfigType
}

export type FeatureFlagsType = {
  favorites: boolean
}

export type DeepLinkingConfig = {
  android: {
    path: string
    applicationId: string
    sha256CertFingerprint: string
  }
  ios: {
    appleAppSiteAssociationAppId: string
    path: string
    pathComment: string
  }
  projectName: string
  customScheme: string
}

export type ThemeType = {
  primaryLight: string
  primaryDark: string
  fontFamily: string
}

export type MapAttribution = {
  /**
   * Load from `project.appMapConfig.attributionName`
   */
  text: string
  /**
   * Load from `project.appMapConfig.attributionUrl`
   */
  url: string
}

export type CommonBuildConfigType = {
  /**
   * Keep this as is with a default for unified app.
   */
  appName: string
  /**
   * Keep this as is with a default for unified app.
   */
  appIcon: string
  /**
   * TODO Do we actually need this anymore?
   */
  projectId: {
    showcase: string
    production: string
    local: string
    staging: string
  }
  /**
   * Redundant, load from well-known URL or GraphQL query relative to App API base URL
   *
   * TODO Should be discussed
   */
  mapStyleUrl: {
    showcase: string
    staging: string
    production: string
    local: string
  }
  /**
   * Load from `project.appMapConfig.initialLatitude`
   */
  mapInitialCoordinatesLat: number
  /**
   * Load from `project.appMapConfig.initialLongitude`
   */
  mapInitialCoordinatesLng: number
  /**
   * Load from `project.appMapConfig.initialZoomLevel`
   */
  mapInitialZoomLevel: number
  /**
   * Load from `project.appMapConfig.*`
   */
  mapAttribution: MapAttribution
  /**
   * TODO Provide different builds for this?
   */
  backendUrl: {
    showcase: string
    staging: string
    production: string
    local: string
  }
  /**
   * Load from `project.sharedAppLocales`
   */
  appLocales: string[]
  /**
   * TODO What is this for?
   */
  localeOverridePath: string | null
  /**
   * Load from `project.appCardBranding`
   */
  cardBranding: {
    headerTextColor: string
    headerColor: string
    headerTitleLeft: string
    headerTitleRight: string
    headerLogo: string
    headerLogoExtraScale: number
    headerLogoPadding: number
    headerContainerPadding: {
      top: number
      left: number
      bottom: number
      right: number
    }
    headerTextFontSize: number
    headerLogoWidth: number
    bodyTextColor: string
    colorPremium: string
    colorStandard: string
    bodyContainerPadding: {
      top: number
      left: number
      bottom: number
      right: number
    }
    bodyLogo: string
    bodyLogoPosition: string
    bodyLogoWidth: number
    bodyLabel: string
    bodyBackgroundImage: boolean
    bodyBackgroundImageUrl: string
    boxDecorationRadius: number
  }
  /**
   * Load from `project.sharedProjectIconSet`.
   */
  iconInAboutTab: string
  /**
   * Keep as is with default for unified app
   */
  introSlidesImages: [string, string, string, string]
  /**
   * TODO Do we want a per project theme in the app?
   */
  theme: ThemeType
  /**
   * Load from `project.sharedStoreCategories`.
   */
  categories: number[]
  /**
   * Load from `project.appFeatureFlags`.
   */
  featureFlags: FeatureFlagsType
  /**
   * TODO This is always `https://${host}/beantragen`, should we keep it?
   */
  applicationUrl: {
    staging: string
    production: string
    local: string
  }
  /**
   * TODO
   */
  applicationQueryKeyName: string | null
  /**
   * TODO
   */
  applicationQueryKeyBirthday: string | null
  /**
   * TODO
   */
  applicationQueryKeyReferenceNumber: string | null
  /**
   * Load from `project.sharedDataPrivacyPolicyUrl`
   */
  dataPrivacyPolicyUrl: string
  /**
   * Load from `project.sharedPublisherAddress`
   */
  publisherAddress: string
  /**
   * Load from `project.sharedPublisherText`
   */
  publisherText: string
  /**
   * Load from `project.sharedDisclaimerText`
   */
  disclaimerText: string
  /**
   * TODO Keep this as is?
   */
  maxCardAmount: number
  /**
   * Is always `activation`.
   *
   * TODO Should we keep this?
   */
  activationPath: string
  /**
   * Keep this as is with a default for unified app.
   */
  deepLinking: DeepLinkingConfig
}

export type AndroidBuildConfigType = CommonBuildConfigType & {
  // Shows the app icon as splash screen on app start.
  applicationId: string
  buildFeatures: {
    excludeLocationPlayServices: boolean
    excludeX86: boolean
  }
  appStoreLink: string
}

export type iOSBuildConfigType = CommonBuildConfigType & {
  // iOS application identifier.
  bundleIdentifier: string
  provisioningProfileSpecifier: string
  appStoreLink: string
}

export default BuildConfigType
