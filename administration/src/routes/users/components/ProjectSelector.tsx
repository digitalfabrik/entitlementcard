import { FormControl, InputLabel, MenuItem, Select } from '@mui/material'
import { Box } from '@mui/system'
import { ReactElement, useId, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useQuery } from 'urql'

import FormAlert from '../../../components/FormAlert'
import { GetProjectsDocument } from '../../../graphql'
import getQueryResult from '../../../util/getQueryResult'

const ProjectSelector = ({
  selectedProject,
  onChange,
}: {
  selectedProject: string | null
  onChange: (project: string) => void
}): ReactElement => {
  const { t } = useTranslation('users')
  const [interacted, setInteracted] = useState(false)
  const labelId = useId()
  const [projectsState, projectsQuery] = useQuery({ query: GetProjectsDocument })
  const projectsQueryResult = getQueryResult(projectsState, projectsQuery)

  if (!projectsQueryResult.successful) {
    return projectsQueryResult.component
  }

  return (
    <>
      <FormControl fullWidth size='small' required>
        <InputLabel shrink={selectedProject !== null} id={labelId}>
          {t('selectProject')}
        </InputLabel>
        <Select
          notched={selectedProject !== null}
          size='small'
          label={t('selectProject')}
          labelId={labelId}
          value={selectedProject ?? ''}
          onBlur={() => setInteracted(true)}
          onChange={e => onChange(e.target.value)}
        >
          {projectsQueryResult.data.projects.map(({ project }) => (
            <MenuItem key={project} value={project}>
              {project}
            </MenuItem>
          ))}
        </Select>
      </FormControl>
      <Box sx={{ marginTop: -2 }}>
        {selectedProject === null && interacted && <FormAlert errorMessage={t('noProjectError')} />}
      </Box>
    </>
  )
}

export default ProjectSelector
