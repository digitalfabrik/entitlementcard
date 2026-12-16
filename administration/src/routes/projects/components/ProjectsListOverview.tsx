import { DomainAdd, DomainAddOutlined } from '@mui/icons-material'
import { Box, Button } from '@mui/material'
import { useSnackbar } from 'notistack'
import { ReactElement, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useMutation } from 'urql'

import Blankslate from '../../../components/Blankslate'
import { messageFromGraphQlError } from '../../../errors'
import { CreateProjectDocument } from '../../../graphql'
import { ProjectFormData, initialProjectFormData } from '../types'
import mapProjectFormData from '../util/mapProjectFormData'
import CreateProjectDialog from './CreateProjectDialog'
import ProjectsListTable, { ProjectsData } from './ProjectsListTable'
import { isProjectFormInvalid } from './form/validation'

const ProjectsListOverview = ({
  data,
  refetchProjects,
}: {
  data: readonly ProjectsData[]
  refetchProjects: () => void
}): ReactElement => {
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
      refetchProjects()
    }
  }

  const createProjectButton = (
    <Button color='primary' variant='contained' startIcon={<DomainAdd />} onClick={openDialog}>
      {t('createProjectButton')}
    </Button>
  )

  return (
    <>
      {data.length === 0 ? (
        <Blankslate
          containerSx={{ m: 4 }}
          icon={<DomainAddOutlined color='disabled' sx={{ fontSize: '64px' }} />}
          title={t('projectsOverviewTitle')}
          description={t('projectsOverviewDescription')}
        >
          {createProjectButton}
        </Blankslate>
      ) : (
        <>
          <Box sx={{ py: 2, justifyContent: 'flex-end', display: 'flex', gap: 2 }}>
            {createProjectButton}
          </Box>
          <ProjectsListTable data={data} />
        </>
      )}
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
    </>
  )
}

export default ProjectsListOverview
