import { ACTIVATION_PATH } from '../constants.js'
import BuildConfigType, { CommonBuildConfigType } from '../types.js'
import publisherText from './publisherText.js'

export const BAYERN_PRODUCTION_ID = 'bayern.ehrenamtskarte.app'
export const BAYERN_STAGING_ID = 'staging.bayern.ehrenamtskarte.app'

const ANDROID_APPLICATION_ID = 'de.nrw.it.giz.ehrensache.bayern.android'
const IOS_BUNDLE_IDENTIFIER = 'de.nrw.it.ehrensachebayern'

const bayernCommon: CommonBuildConfigType = {
  appName: 'Ehrenamt',
  appIcon: 'app_icon_bayern',
  projectId: {
    dev: BAYERN_PRODUCTION_ID,
    production: BAYERN_PRODUCTION_ID,
    staging: BAYERN_STAGING_ID,
  },
  categories: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9],
  appLocales: ['de'],
  publisherText,
  appDeepLinkConfig: {
    projectName: 'bayern',
    customScheme: 'ehrenamtbayern',
    android: {
      applicationId: ANDROID_APPLICATION_ID,
      path: `/${ACTIVATION_PATH}/.*`,
      sha256CertFingerprint:
        '9D:BE:FB:95:02:09:90:B6:8D:4E:06:BA:8A:35:8C:8A:AD:53:4E:98:60:DA:F3:07:B1:3F:E2:8A:24:5D:B2:8B',
    },
    ios: {
      appleAppSiteAssociationAppId: `7272KE28TJ.${IOS_BUNDLE_IDENTIFIER}`,
      path: `/${ACTIVATION_PATH}/*`,
      pathComment: `Matches any URL with a path that starts with /${ACTIVATION_PATH}/.`,
    },
  },
}

export const buildConfigBayern: BuildConfigType = {
  common: bayernCommon,
  android: {
    ...bayernCommon,
    applicationId: ANDROID_APPLICATION_ID,
    buildFeatures: {
      excludeLocationPlayServices: false,
      excludeX86: false,
    },
    appStoreLink: `https://play.google.com/store/apps/details?id=${ANDROID_APPLICATION_ID}`,
  },
  ios: {
    ...bayernCommon,
    bundleIdentifier: IOS_BUNDLE_IDENTIFIER,
    provisioningProfileSpecifier: 'match AppStore de.nrw.it.ehrensachebayern',
    appStoreLink: 'https://apps.apple.com/de/app/ehrenamtskarte-bayern/id1261285110',
  },
}

// The `app-toolbelt` CLI loads the build config of a project via the default export.
export default buildConfigBayern
