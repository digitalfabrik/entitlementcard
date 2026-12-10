import { DomainAddOutlined } from '@mui/icons-material'
import { Stack } from '@mui/material'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

import Blankslate from '../../components/Blankslate'
import RenderGuard from '../../components/RenderGuard'
import { Role } from '../../graphql'

const ProjectsController = (): ReactElement => {
  const { t } = useTranslation('projects')

  return (
    <RenderGuard
      allowedRoles={[Role.ProjectCreator]}
      error={{ description: t('errors:notAuthorizedToManageProjects') }}
    >
      <Stack sx={{ maxWidth: '95vw', m: 2, gap: 2, alignSelf: 'center' }}>
        <Blankslate
          containerSx={{ m: 4 }}
          icon={<DomainAddOutlined color='disabled' sx={{ fontSize: '64px' }} />}
          title={t('projectsOverviewTitle')}
          description={t('projectsOverviewDescription')}
        >
          {null}
        </Blankslate>
      </Stack>
    </RenderGuard>
  )
}

export default ProjectsController
