import { Box, InputAdornment, Stack, Typography } from '@mui/material'
import { ChangeEvent, ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

import CardTextField from '../../../../cards/extensions/components/CardTextField'
import type { ProjectFormData, UpdateProjectFunction } from '../../types'
import { hexColorValidation } from './validation'

type ColorFieldName = 'primaryLightColor' | 'primaryDarkColor'

type SectionProps = {
  project: ProjectFormData
  onUpdateProject: UpdateProjectFunction
  formSendAttempt: boolean
}

const ColorField = ({
  field,
  project,
  onUpdateProject,
  formSendAttempt,
}: SectionProps & { field: ColorFieldName }): ReactElement => {
  const { t } = useTranslation('projectForm')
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
          <InputAdornment position='start'>
            <Box
              component='input'
              type='color'
              aria-label={t(`${field}Label`)}
              value={validation.invalid ? '#000000' : project[field]}
              onChange={(event: ChangeEvent<HTMLInputElement>) =>
                onUpdateProject(field, event.target.value.toUpperCase())
              }
              sx={{ width: 32, height: 24, p: 0, border: 'none' }}
            />
          </InputAdornment>
        ),
      }}
    />
  )
}

const ProjectSectionAppThemeSettings = (props: SectionProps): ReactElement => {
  const { t } = useTranslation('projectForm')

  return (
    <>
      <Typography variant='body2'>{t('appThemeSection')}</Typography>
      <Stack sx={{ flexDirection: 'row', gap: 2 }}>
        <ColorField field='primaryLightColor' {...props} />
        <ColorField field='primaryDarkColor' {...props} />
      </Stack>
    </>
  )
}

export default ProjectSectionAppThemeSettings
