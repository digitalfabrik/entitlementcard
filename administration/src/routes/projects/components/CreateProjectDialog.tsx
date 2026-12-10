import { DomainAdd } from '@mui/icons-material'
import { Stack, Typography } from '@mui/material'
import { grey } from '@mui/material/colors'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'
import { useQuery } from 'urql'

import ConfirmDialog from '../../../components/ConfirmDialog'
import { GetStoreCategoriesDocument } from '../../../graphql'
import getQueryResult from '../../../util/getQueryResult'
import { ProjectFormData, UpdateProjectFunction } from '../types'
import ProjectSectionAppSettings from './form/ProjectSectionAppSettings'
import ProjectSectionGeneralSettings from './form/ProjectSectionGeneralSettings'
import ProjectSectionRegion from './form/ProjectSectionRegion'
import ProjectSectionStoreCategories from './form/ProjectSectionStoreCategories'
import ProjectSectionTexts from './form/ProjectSectionTexts'

const CreateProjectDialog = ({
  open,
  onClose,
  onConfirm,
  loading,
  project,
  onUpdateProject,
  formSendAttempt,
}: {
  open: boolean
  onClose: () => void
  onConfirm: () => void
  loading: boolean
  project: ProjectFormData
  onUpdateProject: UpdateProjectFunction
  formSendAttempt: boolean
}): ReactElement => {
  const { t } = useTranslation('projects')
  const [storeCategoryState, storeCategoryQuery] = useQuery({ query: GetStoreCategoriesDocument })
  const storeCategoryQueryResult = getQueryResult(storeCategoryState, storeCategoryQuery)
  if (!storeCategoryQueryResult.successful) {
    return storeCategoryQueryResult.component
  }

  return (
    <ConfirmDialog
      open={open}
      onClose={onClose}
      title={t('createProjectDialogHeadline')}
      onConfirm={onConfirm}
      loading={loading}
      maxWidth='md'
      closeOnConfirm={false}
      confirmButtonText={t('misc:save')}
      confirmButtonIcon={<DomainAdd />}
    >
      <Stack sx={{ gap: 2 }}>
        <Typography variant='body1' sx={{ color: grey[700] }}>
          {t('createProjectDialogDescription')}
        </Typography>
        <ProjectSectionGeneralSettings
          project={project}
          onUpdateProject={onUpdateProject}
          formSendAttempt={formSendAttempt}
        />
        <ProjectSectionRegion
          project={project}
          onUpdateProject={onUpdateProject}
          formSendAttempt={formSendAttempt}
        />
        <ProjectSectionAppSettings
          project={project}
          onUpdateProject={onUpdateProject}
          formSendAttempt={formSendAttempt}
        />
        <ProjectSectionStoreCategories
          project={project}
          onUpdateProject={onUpdateProject}
          categories={storeCategoryQueryResult.data.categories}
          formSendAttempt={formSendAttempt}
        />
        <ProjectSectionTexts
          project={project}
          onUpdateProject={onUpdateProject}
          formSendAttempt={formSendAttempt}
        />
      </Stack>
    </ConfirmDialog>
  )
}

export default CreateProjectDialog
