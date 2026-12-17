import { Stack, Typography } from '@mui/material'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

import CardTextField from '../../../../cards/extensions/components/CardTextField'
import type { ProjectFormData, UpdateProjectFunction } from '../../types'
import {
  regionIdentifierValidation,
  regionNameValidation,
  regionPrefixValidation,
  regionWebsiteValidation,
} from './validation'

const ProjectSectionRegion = ({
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
        {t('regionSection')}
      </Typography>
      <Stack sx={{ flexDirection: 'row', gap: 2 }}>
        <CardTextField
          label={t('regionPrefixLabel')}
          placeholder={t('regionPrefixPlaceholder')}
          value={project.regionPrefix}
          forceError={formSendAttempt}
          onChange={value => onUpdateProject('regionPrefix', value)}
          showError={regionPrefixValidation(project.regionPrefix).invalid}
          errorMessage={regionPrefixValidation(project.regionPrefix).message}
          sx={{ flex: '0 0 30%' }}
          required
        />
        <CardTextField
          label={t('regionNameLabel')}
          placeholder={t('regionNamePlaceholder')}
          value={project.regionName}
          forceError={formSendAttempt}
          onChange={value => onUpdateProject('regionName', value)}
          showError={regionNameValidation(project.regionName).invalid}
          errorMessage={regionNameValidation(project.regionName).message}
          required
        />
      </Stack>
      <CardTextField
        label={t('regionIdentifierLabel')}
        placeholder='09162'
        value={project.regionIdentifier}
        forceError={formSendAttempt}
        onChange={value => onUpdateProject('regionIdentifier', value)}
        showError={regionIdentifierValidation(project.regionIdentifier).invalid}
        errorMessage={regionIdentifierValidation(project.regionIdentifier).message}
        required
      />
      <CardTextField
        label={t('regionWebsiteLabel')}
        placeholder={t('urlPlaceholder')}
        value={project.regionWebsite}
        forceError={formSendAttempt}
        onChange={value => onUpdateProject('regionWebsite', value)}
        showError={regionWebsiteValidation(project.regionWebsite).invalid}
        errorMessage={regionWebsiteValidation(project.regionWebsite).message}
        required
      />
    </>
  )
}

export default ProjectSectionRegion
