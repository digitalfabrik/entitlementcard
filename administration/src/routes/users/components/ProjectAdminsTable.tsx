import { Edit, PersonAdd, PersonRemove } from '@mui/icons-material'
import { Button, Stack, Typography } from '@mui/material'
import { ReactElement, useState } from 'react'
import { useTranslation } from 'react-i18next'

import { Administrator, Project } from '../../../graphql'
import CreateUserDialog from './CreateUserDialog'
import DeleteUserDialog from './DeleteUserDialog'
import EditUserDialog from './EditUserDialog'
import { StyledTable } from './UsersTable'

type ProjectAdmin = Pick<Administrator, 'id' | 'email' | 'projectLabel' | 'regionId' | 'role'>

const ProjectAdminsEntry = ({
  project,
  projectAdmins,
  onEdit,
  onDelete,
}: {
  project: string
  projectAdmins: readonly ProjectAdmin[]
  onEdit: (admin: ProjectAdmin) => void
  onDelete: (admin: ProjectAdmin) => void
}): ReactElement => {
  const { t } = useTranslation('users')

  if (projectAdmins.length === 0) {
    return (
      <tr>
        <Typography component='td'>{project}</Typography>
        <Typography component='td' colSpan={2}>
          <i>({t('noProjectAdmin')})</i>
        </Typography>
      </tr>
    )
  }

  return (
    <>
      {projectAdmins.map(admin => (
        <tr key={admin.id}>
          <Typography component='td'>{project}</Typography>
          <Typography component='td'>{admin.email}</Typography>
          <td>
            <Stack sx={{ flexDirection: 'row', gap: 1 }}>
              <Button startIcon={<Edit />} size='small' onClick={() => onEdit(admin)}>
                {t('edit')}
              </Button>
              <Button
                startIcon={<PersonRemove />}
                color='error'
                size='small'
                onClick={() => onDelete(admin)}
              >
                {t('delete')}
              </Button>
            </Stack>
          </td>
        </tr>
      ))}
    </>
  )
}

const ProjectAdminsTable = ({
  projects,
  projectAdmins,
  refetch,
}: {
  projects: readonly Pick<Project, 'label'>[]
  projectAdmins: readonly ProjectAdmin[]
  refetch: () => void
}): ReactElement => {
  const { t } = useTranslation('users')
  const [createUserDialogOpen, setCreateUserDialogOpen] = useState(false)
  const [userInEditDialog, setUserInEditDialog] = useState<ProjectAdmin | null>(null)
  const [userInDeleteDialog, setUserInDeleteDialog] = useState<ProjectAdmin | null>(null)

  return (
    <>
      <StyledTable>
        <thead>
          <tr>
            <Typography variant='body1' component='th' sx={{ fontWeight: 'bold' }}>
              {t('project')}
            </Typography>
            <Typography variant='body1' component='th' sx={{ fontWeight: 'bold' }}>
              {t('eMail')}
            </Typography>
            <th>{/* Action Buttons */}</th>
          </tr>
        </thead>
        <tbody>
          {projects.map(({ label }) => (
            <ProjectAdminsEntry
              key={label}
              project={label}
              projectAdmins={projectAdmins.filter(admin => admin.projectLabel === label)}
              onEdit={setUserInEditDialog}
              onDelete={setUserInDeleteDialog}
            />
          ))}
        </tbody>
      </StyledTable>
      <div style={{ padding: '16px', textAlign: 'center' }}>
        <Button startIcon={<PersonAdd />} onClick={() => setCreateUserDialogOpen(true)}>
          {t('addUser')}
        </Button>
        <CreateUserDialog
          isOpen={createUserDialogOpen}
          onClose={() => setCreateUserDialogOpen(false)}
          onSuccess={refetch}
          regionIdOverride={null}
        />
      </div>
      <EditUserDialog
        key={userInEditDialog?.id}
        selectedUser={userInEditDialog}
        onClose={() => setUserInEditDialog(null)}
        onSuccess={refetch}
        regionIdOverride={null}
      />
      <DeleteUserDialog
        selectedUser={userInDeleteDialog}
        onClose={() => setUserInDeleteDialog(null)}
        onSuccess={refetch}
      />
    </>
  )
}

export default ProjectAdminsTable
