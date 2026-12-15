export type BuildConfigType = {
  common: CommonBuildConfigType
  android: AndroidBuildConfigType
  ios: iOSBuildConfigType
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

/** A generic type for values that are specific to deployment environment. */
export type EnvironmentSpecific<T> = {
  staging: T
  production: T
  dev: T
}

export type CommonBuildConfigType = {
  appName: string
  /** Deeplink settings for the app */
  appDeepLinkConfig: DeepLinkingConfig
  appIcon: string
  appLocales: string[]
  categories: number[]
  publisherText: string
  /**
   * A generic project ID
   *
   * Also used as hostname and file name in various places, e.g. for deep links in the native app manifests.
   */
  projectId: EnvironmentSpecific<string>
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
