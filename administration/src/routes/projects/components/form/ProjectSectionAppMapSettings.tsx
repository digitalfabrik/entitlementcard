import { Stack, Typography } from '@mui/material'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

import CardTextField from '../../../../cards/extensions/components/CardTextField'
import type { ProjectFormData, UpdateProjectFunction } from '../../types'
import { latitudeValidation, longitudeValidation, zoomLevelValidation } from './validation'

const ProjectSectionAppMapSettings = ({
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
      <Typography variant='body2'>{t('mapDescription')}</Typography>
      <Stack sx={{ flexDirection: 'row', gap: 2 }}>
        <CardTextField
          label={t('latitudeLabel')}
          placeholder='49.4521'
          value={project.latitude}
          forceError={formSendAttempt}
          onChange={value => onUpdateProject('latitude', value)}
          showError={latitudeValidation(project.latitude).invalid}
          errorMessage={latitudeValidation(project.latitude).message}
          required
        />
        <CardTextField
          label={t('longitudeLabel')}
          placeholder='11.0767'
          value={project.longitude}
          forceError={formSendAttempt}
          onChange={value => onUpdateProject('longitude', value)}
          showError={longitudeValidation(project.longitude).invalid}
          errorMessage={longitudeValidation(project.longitude).message}
          required
        />
        <CardTextField
          label={t('zoomLevelLabel')}
          placeholder='10'
          value={project.zoomLevel}
          forceError={formSendAttempt}
          onChange={value => onUpdateProject('zoomLevel', value)}
          showError={zoomLevelValidation(project.zoomLevel).invalid}
          errorMessage={zoomLevelValidation(project.zoomLevel).message}
          required
        />
      </Stack>
    </>
  )
}

export default ProjectSectionAppMapSettings
