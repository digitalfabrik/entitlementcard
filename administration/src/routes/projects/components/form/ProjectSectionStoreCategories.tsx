import {
  Checkbox,
  FormControl,
  InputLabel,
  ListItemText,
  MenuItem,
  Select,
  Stack,
  Typography,
} from '@mui/material'
import { ReactElement, useId, useState } from 'react'
import { useTranslation } from 'react-i18next'

import FormAlert from '../../../../components/FormAlert'
import { Category } from '../../../../graphql'
import type { ProjectFormData, UpdateProjectFunction } from '../../types'
import { storeCategoriesValidation } from './validation'

const ProjectSectionStoreCategories = ({
  project,
  onUpdateProject,
  categories,
  formSendAttempt,
}: {
  project: ProjectFormData
  onUpdateProject: UpdateProjectFunction
  categories: Category[]
  formSendAttempt: boolean
}): ReactElement => {
  const { t } = useTranslation('projectForm')
  const labelId = useId()
  const [interacted, setInteracted] = useState(false)
  const sortedCategories = [...categories].sort((a, b) => a.name.localeCompare(b.name, 'de'))
  const validation = storeCategoriesValidation(project.storeCategoryIds)
  const showError = (interacted || formSendAttempt) && validation.invalid

  return (
    <>
      <Typography variant='h6' sx={{ marginY: 0.5 }}>
        {t('categorySection')}
      </Typography>
      <Stack sx={{ flexDirection: 'row', gap: 2, alignItems: 'center' }}>
        <FormControl fullWidth size='small' required error={showError}>
          <InputLabel id={labelId}>{t('selectCategories')}</InputLabel>
          <Select
            labelId={labelId}
            label={t('selectCategories')}
            multiple
            value={project.storeCategoryIds}
            onChange={event => {
              const { value } = event.target
              if (Array.isArray(value)) {
                onUpdateProject('storeCategoryIds', value)
              }
            }}
            onClose={() => setInteracted(true)}
            renderValue={selectedIds =>
              sortedCategories
                .filter(category => selectedIds.includes(category.id))
                .map(category => category.name)
                .join(', ')
            }
          >
            {sortedCategories.map(category => (
              <MenuItem key={category.id} value={category.id}>
                <Checkbox checked={project.storeCategoryIds.includes(category.id)} size='small' />
                <ListItemText primary={category.name} />
              </MenuItem>
            ))}
          </Select>
        </FormControl>
        <Typography variant='body2' sx={{ whiteSpace: 'nowrap' }}>
          {t('selectedCategoriesCount', {
            selected: project.storeCategoryIds.length,
            total: categories.length,
          })}
        </Typography>
      </Stack>
      {showError && <FormAlert errorMessage={validation.message} />}
    </>
  )
}

export default ProjectSectionStoreCategories
