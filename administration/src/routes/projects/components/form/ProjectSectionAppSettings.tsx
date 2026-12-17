import { Typography } from '@mui/material'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

import type { ProjectFormData, UpdateProjectFunction } from '../../types'
import ProjectSectionAppMapSettings from './ProjectSectionAppMapSettings'
import ProjectSectionAppThemeSettings from './ProjectSectionAppThemeSettings'

const ProjectSectionAppSettings = ({
  project,
  onUpdateProject,
  formSendAttempt,
}: {
  project: ProjectFormData
  onUpdateProject: UpdateProjectFunction
  formSendAttempt: boolean
}): ReactElement => {
  const { t } = useTranslation('projectForm')

  return (
    <>
      <Typography variant='h6' sx={{ marginY: 0.5 }}>
        {t('appSettingsSection')}
      </Typography>
      <ProjectSectionAppMapSettings
        project={project}
        onUpdateProject={onUpdateProject}
        formSendAttempt={formSendAttempt}
      />
      <ProjectSectionAppThemeSettings
        project={project}
        onUpdateProject={onUpdateProject}
        formSendAttempt={formSendAttempt}
      />
    </>
  )
}

export default ProjectSectionAppSettings
