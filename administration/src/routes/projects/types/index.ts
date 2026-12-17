import { ProjectState, ProjectTextLabel, ProjectType } from '../../../graphql'

export const projectTextLabels: ProjectTextLabel[] = [
  ProjectTextLabel.ProjectName,
  ProjectTextLabel.PublisherText,
  ProjectTextLabel.PublisherAddress,
  ProjectTextLabel.DisclaimerContent,
  ProjectTextLabel.DataPrivacyHeadline,
  ProjectTextLabel.DataPrivacyContent,
  ProjectTextLabel.SenderSignature,
]

export const multiLineTextLabels: ProjectTextLabel[] = [
  ProjectTextLabel.PublisherText,
  ProjectTextLabel.PublisherAddress,
  ProjectTextLabel.DisclaimerContent,
  ProjectTextLabel.DataPrivacyContent,
  ProjectTextLabel.SenderSignature,
]

export type ProjectFormData = {
  label: string
  type: ProjectType
  state: ProjectState
  adminUiBaseUrl: string
  appDownloadLink: string
  adminTimeZoneDefault: string
  latitude: string
  longitude: string
  zoomLevel: string
  primaryLightColor: string
  primaryDarkColor: string
  storeCategoryIds: number[]
  regionName: string
  regionPrefix: string
  regionIdentifier: string
  regionWebsite: string
  texts: Record<ProjectTextLabel, string>
}

export type UpdateProjectFunction = <K extends keyof ProjectFormData>(
  field: K,
  value: ProjectFormData[K],
) => void

export const initialProjectFormData = (): ProjectFormData => ({
  label: '',
  type: ProjectType.Collective,
  state: ProjectState.Onboarding,
  adminUiBaseUrl: '',
  appDownloadLink: '',
  adminTimeZoneDefault: 'Europe/Berlin',
  latitude: '',
  longitude: '',
  zoomLevel: '',
  primaryLightColor: '',
  primaryDarkColor: '',
  storeCategoryIds: [],
  regionName: '',
  regionPrefix: '',
  regionIdentifier: '',
  regionWebsite: '',
  texts: Object.fromEntries(projectTextLabels.map(label => [label, ''])) as Record<
    ProjectTextLabel,
    string
  >,
})
