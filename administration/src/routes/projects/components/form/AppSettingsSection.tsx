import { Typography } from '@mui/material'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

import type { ProjectFormData, UpdateProjectFunction } from '../../types'
import AppThemeSection from './AppThemeSection'
import MapSection from './MapSection'

const AppSettingsSection = ({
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
      <MapSection
        project={project}
        onUpdateProject={onUpdateProject}
        formSendAttempt={formSendAttempt}
      />
      <AppThemeSection
        project={project}
        onUpdateProject={onUpdateProject}
        formSendAttempt={formSendAttempt}
      />
    </>
  )
}

export default AppSettingsSection
