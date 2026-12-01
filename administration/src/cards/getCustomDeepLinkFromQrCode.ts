import { create, toBinary } from '@bufbuild/protobuf'
import { ACTIVATION_FRAGMENT, ACTIVATION_PATH } from 'build-configs'

import { QrCodeSchema } from '../card_pb'
import { ProjectConfig } from '../project-configs'
import { getBuildConfig } from '../util/getBuildConfig'
import { uint8ArrayToBase64 } from './base64'
import type { PdfQrCode } from './pdf/elements'

const getCustomDeepLinkFromQrCode = (projectConfig: ProjectConfig, qrCode: PdfQrCode): string => {
  const qrCodeContent = toBinary(QrCodeSchema, create(QrCodeSchema, { qrCode }))
  const buildConfig = getBuildConfig(projectConfig.projectId)
  const host = buildConfig.common.projectId.production
  const scheme = buildConfig.common.appDeepLinkConfig.customScheme
  const fragment = encodeURIComponent(uint8ArrayToBase64(qrCodeContent))

  return `${scheme}://${host}/${ACTIVATION_PATH}/${ACTIVATION_FRAGMENT}#${fragment}`
}

export default getCustomDeepLinkFromQrCode
