import { Stack } from '@mui/material'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'
import { useQuery } from 'urql'

import RenderGuard from '../../components/RenderGuard'
import { GetProjectsDocument, Role } from '../../graphql'
import getQueryResult from '../../util/getQueryResult'
import ProjectsListOverview from './components/ProjectsListOverview'

const ProjectsController = (): ReactElement => {
  const { t } = useTranslation('projects')
  const [projectsState, projectsQuery] = useQuery({ query: GetProjectsDocument })

  const projectsQueryResult = getQueryResult(projectsState, projectsQuery)

  if (!projectsQueryResult.successful) {
    return projectsQueryResult.component
  }
  const { projects } = projectsQueryResult.data

  const refetchProjects = () => {
    projectsQuery({ requestPolicy: 'network-only' })
  }

  return (
    <RenderGuard
      allowedRoles={[Role.ProjectCreator]}
      error={{ description: t('errors:notAuthorizedToManageProjects') }}
    >
      <Stack sx={{ maxWidth: '95vw', m: 2, gap: 2, alignSelf: 'center' }}>
        <ProjectsListOverview data={projects} refetchProjects={refetchProjects} />
      </Stack>
    </RenderGuard>
  )
}

export default ProjectsController
