import { ProjectInput } from '../../../graphql'
import { parseDecimal } from '../components/form/validation'
import { ProjectFormData, multiLineTextLabels, projectTextLabels } from '../types'
import hexToArgb from './hexToArgb'
import sanitizeProjectText from './sanitizeProjectText'

const mapProjectFormData = (project: ProjectFormData): ProjectInput => ({
  label: project.label.trim(),
  type: project.type,
  state: project.state,
  adminUiBaseUrl: project.adminUiBaseUrl.trim(),
  appDownloadLink: project.appDownloadLink.trim(),
  adminTimeZoneDefault: project.adminTimeZoneDefault,
  mapConfig: {
    initialFocus: { lat: parseDecimal(project.latitude), lng: parseDecimal(project.longitude) },
    initialZoomLevel: parseDecimal(project.zoomLevel),
  },
  appTheme: {
    primaryLightColor: hexToArgb(project.primaryLightColor.trim()),
    primaryDarkColor: hexToArgb(project.primaryDarkColor.trim()),
  },
  storeCategoryIds: project.storeCategoryIds,
  region: {
    name: project.regionName.trim(),
    prefix: project.regionPrefix.trim(),
    regionIdentifier: project.regionIdentifier.trim(),
    website: project.regionWebsite.trim(),
  },
  texts: projectTextLabels.map(label => ({
    label,
    content: multiLineTextLabels.includes(label)
      ? sanitizeProjectText(project.texts[label])
      : project.texts[label].trim(),
  })),
})

export default mapProjectFormData
