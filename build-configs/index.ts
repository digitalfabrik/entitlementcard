export {
  buildConfigNuernberg,
  NUERNBERG_PRODUCTION_ID,
  NUERNBERG_STAGING_ID,
} from './nuernberg/index.js'
export { buildConfigBayern, BAYERN_PRODUCTION_ID, BAYERN_STAGING_ID } from './bayern/index.js'
export { buildConfigKoblenz, KOBLENZ_PRODUCTION_ID, KOBLENZ_STAGING_ID } from './koblenz/index.js'
export * from './constants.js'
export type { BuildConfig, DeepLinkingConfig } from './types.js'
