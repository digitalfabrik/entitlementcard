import {
  ACTIVATION_FRAGMENT,
  ACTIVATION_PATH,
  buildConfigBayern,
  buildConfigKoblenz,
} from 'build-configs'
import { describe, expect, it } from 'vitest'

import getCustomDeepLinkFromActivationCode from './getCustomDeepLinkFromActivationCode'

describe('Custom scheme deepLink generation', () => {
  const activationCodeFromUrl = '#ChsKGQoJVGhlYSBUZXN0ENOiARoICgIIACICCAA%3D'
  const buildConfigs = [{ buildConfig: buildConfigBayern }, { buildConfig: buildConfigKoblenz }]

  it.each(buildConfigs)(
    'should generate a correct link for $buildConfig.common.projectId.production',
    ({ buildConfig }) => {
      const host = buildConfig.common.projectId.production
      const scheme = buildConfig.common.appDeepLinkConfig.customScheme

      expect(getCustomDeepLinkFromActivationCode(activationCodeFromUrl, buildConfig)).toBe(
        `${scheme}://${host}/${ACTIVATION_PATH}/${ACTIVATION_FRAGMENT}${activationCodeFromUrl}`,
      )
    },
  )
})
