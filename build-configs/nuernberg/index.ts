import { ACTIVATION_PATH } from '../constants.js'
import BuildConfigType, { CommonBuildConfigType } from '../types.js'
import publisherText from './publisherText.js'

export const NUERNBERG_PRODUCTION_ID = 'nuernberg.sozialpass.app'
export const NUERNBERG_STAGING_ID = 'staging.nuernberg.sozialpass.app'

const ANDROID_APPLICATION_ID = 'app.entitlementcard.nuernberg'
const IOS_BUNDLE_IDENTIFIER = 'app.sozialpass.nuernberg'

const nuernbergCommon: CommonBuildConfigType = {
  appName: 'Nürnberg-Pass',
  appIcon: 'app_icon_nuernberg',
  projectId: {
    dev: NUERNBERG_PRODUCTION_ID,
    production: NUERNBERG_PRODUCTION_ID,
    staging: NUERNBERG_STAGING_ID,
  },
  categories: [9, 10, 11, 12, 13, 14, 15, 16, 17, 18],
  appLocales: ['de', 'en'],
  publisherText,
  appDeepLinkConfig: {
    projectName: 'nuernberg',
    customScheme: 'nuernbergpass',
    android: {
      applicationId: ANDROID_APPLICATION_ID,
      path: `/${ACTIVATION_PATH}/.*`,
      sha256CertFingerprint:
        'BC:46:1D:87:A8:DC:3F:39:0E:68:D6:4A:D7:39:43:BD:24:98:5B:76:D6:7E:96:2E:C2:03:AE:E3:35:42:3D:2D',
    },
    ios: {
      appleAppSiteAssociationAppId: `7272KE28TJ.${IOS_BUNDLE_IDENTIFIER}`,
      path: `/${ACTIVATION_PATH}/*`,
      pathComment: `Matches any URL with a path that starts with /${ACTIVATION_PATH}/.`,
    },
  },
}

export const buildConfigNuernberg: BuildConfigType = {
  common: nuernbergCommon,
  android: {
    ...nuernbergCommon,
    applicationId: ANDROID_APPLICATION_ID,
    buildFeatures: {
      excludeLocationPlayServices: false,
      excludeX86: false,
    },
    appStoreLink: `https://play.google.com/store/apps/details?id=${ANDROID_APPLICATION_ID}`,
  },
  ios: {
    ...nuernbergCommon,
    bundleIdentifier: IOS_BUNDLE_IDENTIFIER,
    provisioningProfileSpecifier: 'match AppStore app.sozialpass.nuernberg',
    appStoreLink: 'https://apps.apple.com/de/app/n%C3%BCrnberg-pass/id1667599309',
  },
}

// The `app-toolbelt` CLI loads the build config of a project via the default export.
export default buildConfigNuernberg
