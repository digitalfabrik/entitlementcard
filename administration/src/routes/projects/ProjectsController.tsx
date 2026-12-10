import { DomainAdd, DomainAddOutlined } from '@mui/icons-material'
import { Button, Stack } from '@mui/material'
import { useSnackbar } from 'notistack'
import { ReactElement, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useMutation } from 'urql'

import Blankslate from '../../components/Blankslate'
import RenderGuard from '../../components/RenderGuard'
import { messageFromGraphQlError } from '../../errors'
import { CreateProjectDocument, Role } from '../../graphql'
import CreateProjectDialog from './components/CreateProjectDialog'
import { isProjectFormInvalid } from './components/form/validation'
import { ProjectFormData, initialProjectFormData } from './types'
import mapProjectFormData from './util/mapProjectFormData'

const ProjectsController = (): ReactElement => {
  const { t } = useTranslation('projects')
  const { enqueueSnackbar } = useSnackbar()
  const [dialogOpen, setDialogOpen] = useState(false)
  const [formSendAttempt, setFormSendAttempt] = useState(false)
  const [project, setProject] = useState<ProjectFormData>(initialProjectFormData)
  const [createProjectState, createProjectMutation] = useMutation(CreateProjectDocument)

  const updateProject = <K extends keyof ProjectFormData>(field: K, value: ProjectFormData[K]) => {
    setProject(prevProject => ({ ...prevProject, [field]: value }))
  }

  const openDialog = () => {
    setProject(initialProjectFormData())
    setFormSendAttempt(false)
    setDialogOpen(true)
  }

  const saveProject = async () => {
    setFormSendAttempt(true)
    if (isProjectFormInvalid(project)) {
      enqueueSnackbar(t('projectForm:errorInvalidProjectForm'), { variant: 'error' })
      return
    }
    const result = await createProjectMutation({ project: mapProjectFormData(project) })
    if (result.error) {
      const { title } = messageFromGraphQlError(result.error)
      enqueueSnackbar(title, { variant: 'error' })
    } else {
      enqueueSnackbar(t('projectCreated'), { variant: 'success' })
      setDialogOpen(false)
    }
  }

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
          <Button
            color='primary'
            variant='contained'
            startIcon={<DomainAdd />}
            onClick={openDialog}
          >
            {t('createProjectButton')}
          </Button>
        </Blankslate>
      </Stack>
      {dialogOpen && (
        <CreateProjectDialog
          open={dialogOpen}
          onClose={() => setDialogOpen(false)}
          onConfirm={saveProject}
          loading={createProjectState.fetching}
          project={project}
          onUpdateProject={updateProject}
          formSendAttempt={formSendAttempt}
        />
      )}
    </RenderGuard>
  )
}

export default ProjectsController
