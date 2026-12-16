import { ACTIVATION_PATH } from '../constants.js'
import BuildConfigType, { CommonBuildConfigType } from '../types.js'
import publisherText from './publisherText.js'

export const KOBLENZ_PRODUCTION_ID = 'koblenz.sozialpass.app'
export const KOBLENZ_STAGING_ID = 'staging.koblenz.sozialpass.app'

const ANDROID_APPLICATION_ID = 'app.sozialpass.koblenz'
const IOS_BUNDLE_IDENTIFIER = 'app.sozialpass.koblenz'

const koblenzCommon: CommonBuildConfigType = {
  appName: 'KoblenzPass',
  appIcon: 'app_icon_koblenz',
  projectId: {
    dev: KOBLENZ_PRODUCTION_ID,
    production: KOBLENZ_PRODUCTION_ID,
    staging: KOBLENZ_STAGING_ID,
  },
  categories: [9, 10, 11, 12, 13, 14, 15, 16, 17, 18],
  appLocales: ['de'],
  publisherText,
  appDeepLinkConfig: {
    projectName: 'koblenz',
    customScheme: 'koblenzpass',
    android: {
      applicationId: ANDROID_APPLICATION_ID,
      path: `/${ACTIVATION_PATH}/.*`,
      sha256CertFingerprint:
        '87:56:79:B8:71:5C:50:D4:25:7D:40:62:BD:45:B4:B5:F7:15:1B:E6:65:1B:82:6D:35:BE:BC:57:87:8A:CA:7A',
    },
    ios: {
      appleAppSiteAssociationAppId: `7272KE28TJ.${IOS_BUNDLE_IDENTIFIER}`,
      path: `/${ACTIVATION_PATH}/*`,
      pathComment: `Matches any URL with a path that starts with /${ACTIVATION_PATH}/.`,
    },
  },
}

export const buildConfigKoblenz: BuildConfigType = {
  common: koblenzCommon,
  android: {
    ...koblenzCommon,
    applicationId: ANDROID_APPLICATION_ID,
    buildFeatures: {
      excludeLocationPlayServices: false,
      excludeX86: false,
    },
    appStoreLink: `https://play.google.com/store/apps/details?id=${ANDROID_APPLICATION_ID}`,
  },
  ios: {
    ...koblenzCommon,
    bundleIdentifier: IOS_BUNDLE_IDENTIFIER,
    provisioningProfileSpecifier: 'match AppStore app.sozialpass.koblenz',
    appStoreLink: 'https://apps.apple.com/de/app/koblenzpass/id6670392532',
  },
}

// The `app-toolbelt` CLI loads the build config of a project via the default export.
export default buildConfigKoblenz
