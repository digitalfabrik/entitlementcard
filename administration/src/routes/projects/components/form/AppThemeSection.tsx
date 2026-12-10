import { Stack, Typography } from '@mui/material'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

import CardTextField from '../../../../cards/extensions/components/CardTextField'
import type { ProjectFormData, UpdateProjectFunction } from '../../types'
import { hexColorValidation } from './validation'

type ColorField = 'primaryLightColor' | 'primaryDarkColor'

const AppThemeSection = ({
  project,
  onUpdateProject,
  formSendAttempt,
}: {
  project: ProjectFormData
  onUpdateProject: UpdateProjectFunction
  formSendAttempt: boolean
}): ReactElement => {
  const { t } = useTranslation('projectForm')

  const colorField = (field: ColorField) => {
    const validation = hexColorValidation(project[field])
    return (
      <CardTextField
        label={t(`${field}Label`)}
        placeholder='#8377A9'
        value={project[field]}
        forceError={formSendAttempt}
        onChange={value => onUpdateProject(field, value)}
        showError={validation.invalid}
        errorMessage={validation.message}
        required
        inputProps={{
          startAdornment: (
            <input
              type='color'
              aria-label={t(`${field}Label`)}
              value={validation.invalid ? '#000000' : project[field]}
              onChange={event => onUpdateProject(field, event.target.value.toUpperCase())}
              style={{ width: 32, height: 24, marginRight: 8, padding: 0, border: 'none' }}
            />
          ),
        }}
      />
    )
  }

  return (
    <>
      <Typography variant='body2'>{t('appThemeSection')}</Typography>
      <Stack sx={{ flexDirection: 'row', gap: 2 }}>
        {colorField('primaryLightColor')}
        {colorField('primaryDarkColor')}
      </Stack>
    </>
  )
}

export default AppThemeSection
