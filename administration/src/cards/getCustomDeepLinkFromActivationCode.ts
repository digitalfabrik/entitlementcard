import { ACTIVATION_FRAGMENT, ACTIVATION_PATH, BuildConfigType } from 'build-configs'

const getCustomSchemeDeepLinkFromCode = (
  activationCode: string,
  buildConfig: BuildConfigType,
): string => {
  const host = buildConfig.common.projectId.production
  const scheme = buildConfig.common.appDeepLinkConfig.customScheme

  return `${scheme}://${host}/${ACTIVATION_PATH}/${ACTIVATION_FRAGMENT}${activationCode}`
}
export default getCustomSchemeDeepLinkFromCode
