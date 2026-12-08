import { Typography } from '@mui/material'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

import { Administrator, Project } from '../../../graphql'
import { StyledTable } from './UsersTable'

type ProjectAdmin = Pick<Administrator, 'id' | 'email' | 'project'>

const ProjectAdminsTable = ({
  projects,
  projectAdmins,
}: {
  projects: readonly Pick<Project, 'project'>[]
  projectAdmins: readonly ProjectAdmin[]
}): ReactElement => {
  const { t } = useTranslation('users')

  return (
    <StyledTable>
      <thead>
        <tr>
          <Typography variant='body1' component='th' sx={{ fontWeight: 'bold' }}>
            {t('project')}
          </Typography>
          <Typography variant='body1' component='th' sx={{ fontWeight: 'bold' }}>
            {t('eMail')}
          </Typography>
        </tr>
      </thead>
      <tbody>
        {projects.map(({ project }) => {
          const adminsOfProject = projectAdmins.filter(admin => admin.project === project)
          if (adminsOfProject.length === 0) {
            return (
              <tr key={project}>
                <Typography component='td'>{project}</Typography>
                <Typography component='td'>
                  <i>({t('noProjectAdmin')})</i>
                </Typography>
              </tr>
            )
          }
          return adminsOfProject.map(admin => (
            <tr key={admin.id}>
              <Typography component='td'>{project}</Typography>
              <Typography component='td'>{admin.email}</Typography>
            </tr>
          ))
        })}
      </tbody>
    </StyledTable>
  )
}

export default ProjectAdminsTable
