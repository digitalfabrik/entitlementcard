import { Typography } from '@mui/material'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

import CardTextField from '../../../../cards/extensions/components/CardTextField'
import {
  type ProjectFormData,
  type UpdateProjectFunction,
  plainTextLabels,
  projectTextLabels,
} from '../../types'
import { textValidation } from './validation'

const TextsSection = ({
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
        {t('textsSection')}
      </Typography>
      <Typography variant='body2'>{t('textsDescription')}</Typography>
      {projectTextLabels.map(label => {
        const singleLine = plainTextLabels.includes(label)
        const validation = textValidation(label, project.texts[label])
        return (
          <CardTextField
            key={label}
            label={t(`textLabels.${label}`)}
            placeholder={singleLine ? t('plainTextPlaceholder') : t('textPlaceholder')}
            value={project.texts[label]}
            forceError={formSendAttempt}
            onChange={value => onUpdateProject('texts', { ...project.texts, [label]: value })}
            showError={validation.invalid}
            errorMessage={validation.message}
            rows={singleLine ? 1 : 4}
            multiline={!singleLine}
            sx={singleLine ? undefined : { '& textarea': { resize: 'vertical' } }}
            required
          />
        )
      })}
    </>
  )
}

export default TextsSection
