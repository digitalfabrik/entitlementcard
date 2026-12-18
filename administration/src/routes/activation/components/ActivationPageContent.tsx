import { ReactElement } from 'react'

import getCustomDeepLinkFromActivationCode from '../../../cards/getCustomDeepLinkFromActivationCode'
import ProjectSwitcher from '../../../components/ProjectSwitcher'
import { ProjectConfig } from '../../../project-configs'
import { ActivationText } from '../../../project-configs/common/ActivationText'
import { getBuildConfig } from '../../../util/getBuildConfig'

const ActivationPageContent = ({
  config,
  activationCode,
}: {
  config: ProjectConfig
  activationCode: string
}): ReactElement => {
  if (!config.activation) {
    return <ProjectSwitcher />
  }
  const { downloadLink } = config.activation

  return (
    <ActivationText
      applicationName={config.name}
      downloadLink={downloadLink}
      deepLink={getCustomDeepLinkFromActivationCode(
        activationCode,
        getBuildConfig(window.location.hostname),
      )}
    />
  )
}

export default ActivationPageContent
