import { Typography } from '@mui/material'
import { ReactElement, useId } from 'react'
import { useTranslation } from 'react-i18next'

import CardTextField from '../../../../cards/extensions/components/CardTextField'
import CustomSelect from '../../../../components/CustomSelect'
import { ProjectState } from '../../../../graphql'
import type { ProjectFormData, UpdateProjectFunction } from '../../types'
import { httpsUrlValidation, projectLabelValidation, timeZoneValidation } from './validation'

const projectStates = [ProjectState.Onboarding, ProjectState.Active, ProjectState.Offboarding]
const timeZones = Intl.supportedValuesOf('timeZone').map(timeZone => ({
  id: timeZone,
  name: timeZone,
}))

const ProjectSection = ({
  project,
  onUpdateProject,
  formSendAttempt,
}: {
  project: ProjectFormData
  onUpdateProject: UpdateProjectFunction
  formSendAttempt: boolean
}): ReactElement => {
  const { t } = useTranslation('projectForm')
  const stateLabelId = useId()
  const timeZoneLabelId = useId()

  return (
    <>
      <Typography variant='h6' sx={{ marginY: 0.5 }}>
        {t('projectSection')}
      </Typography>
      <CardTextField
        label={t('labelLabel')}
        placeholder={t('labelPlaceholder')}
        value={project.label}
        forceError={formSendAttempt}
        onChange={value => onUpdateProject('label', value)}
        showError={projectLabelValidation(project.label).invalid}
        errorMessage={projectLabelValidation(project.label).message}
        required
      />
      <CardTextField
        label={t('adminUiBaseUrlLabel')}
        placeholder={t('urlPlaceholder')}
        value={project.adminUiBaseUrl}
        forceError={formSendAttempt}
        onChange={value => onUpdateProject('adminUiBaseUrl', value)}
        showError={httpsUrlValidation(project.adminUiBaseUrl).invalid}
        errorMessage={httpsUrlValidation(project.adminUiBaseUrl).message}
        required
      />
      <CardTextField
        label={t('appDownloadLinkLabel')}
        placeholder={t('urlPlaceholder')}
        value={project.appDownloadLink}
        forceError={formSendAttempt}
        onChange={value => onUpdateProject('appDownloadLink', value)}
        showError={httpsUrlValidation(project.appDownloadLink).invalid}
        errorMessage={httpsUrlValidation(project.appDownloadLink).message}
        required
      />
      <CustomSelect
        id={timeZoneLabelId}
        label={t('timeZoneLabel')}
        options={timeZones}
        value={project.adminTimeZoneDefault}
        forceError={formSendAttempt}
        onChange={value => onUpdateProject('adminTimeZoneDefault', String(value))}
        showError={timeZoneValidation(project.adminTimeZoneDefault).invalid}
        errorMessage={timeZoneValidation(project.adminTimeZoneDefault).message}
        fullWidth
        required
      />
      <CustomSelect
        id={stateLabelId}
        label={t('stateLabel')}
        options={projectStates.map(state => ({ id: state, name: t(`states.${state}`) }))}
        value={project.state}
        onChange={value => onUpdateProject('state', value as ProjectState)}
        showError={false}
        errorMessage={null}
        fullWidth
        required
      />
    </>
  )
}

export default ProjectSection
