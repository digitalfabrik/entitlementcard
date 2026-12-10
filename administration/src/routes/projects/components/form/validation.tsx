import { ReactElement } from 'react'
import { Trans } from 'react-i18next'

import { ProjectTextLabel } from '../../../../graphql'
import { ProjectFormData, multiLineTextLabels, projectTextLabels } from '../../types'

const validationConstants = {
  label: { max: 50 },
  regionName: { max: 100 },
  regionPrefix: { max: 30 },
  regionWebsite: { max: 400 },
  latitude: { min: -90, max: 90 },
  longitude: { min: -180, max: 180 },
  zoomLevel: { min: 4, max: 18 },
}

/**
 * Lowercase domain with at least two dot separated parts, e.g. `hof.sozialpass.app`.
 * Parts consist of letters and digits and may contain single hyphens, but must not start or end with one.
 */
const PROJECT_LABEL_REGEX = /^[a-z0-9]+(-[a-z0-9]+)*(\.[a-z0-9]+(-[a-z0-9]+)*)+$/
/** Exactly five digits, e.g. the official district key (Kreisschlüssel) `09464`. */
const REGION_IDENTIFIER_REGEX = /^\d{5}$/
/** Hex color with a leading `#` and six hex digits, e.g. `#8377A9`. */
const HEX_COLOR_REGEX = /^#[0-9a-fA-F]{6}$/
/** Matches if the text contains `<` or `>`, which indicates HTML. */
const HTML_CHARACTERS_REGEX = /[<>]/

export type FormValidation = {
  readonly invalid: boolean
  readonly message: string | ReactElement | null
}

const validResult: FormValidation = { invalid: false, message: null }

const error = (i18nKey: string, values?: Record<string, number>): FormValidation => ({
  invalid: true,
  message: <Trans i18nKey={i18nKey} values={values} />,
})

const requiredFieldError = (): FormValidation => error('projectForm:errorRequiredField')

export const parseDecimal = (value: string): number => Number(value.trim().replace(',', '.'))

const requiredMaxLength = (value: string, max: number): FormValidation => {
  const trimmedValue = value.trim()
  if (!trimmedValue) {
    return requiredFieldError()
  }
  if (trimmedValue.length > max) {
    return error('projectForm:errorMaxChars', { max })
  }
  return validResult
}

export const projectLabelValidation = (label: string): FormValidation => {
  const lengthValidation = requiredMaxLength(label, validationConstants.label.max)
  if (lengthValidation.invalid) {
    return lengthValidation
  }
  return PROJECT_LABEL_REGEX.test(label.trim())
    ? validResult
    : error('projectForm:errorInvalidLabel')
}

export const httpsUrlValidation = (url: string, max?: number): FormValidation => {
  const lengthValidation = requiredMaxLength(url, max ?? Number.MAX_SAFE_INTEGER)
  if (lengthValidation.invalid) {
    return lengthValidation
  }
  try {
    const parsedUrl = new URL(url.trim())
    return parsedUrl.protocol === 'https:' && parsedUrl.hostname
      ? validResult
      : error('projectForm:errorInvalidUrl')
  } catch {
    return error('projectForm:errorInvalidUrl')
  }
}

export const timeZoneValidation = (timeZone: string): FormValidation =>
  Intl.supportedValuesOf('timeZone').includes(timeZone) ? validResult : requiredFieldError()

const numberInRangeValidation = (
  value: string,
  { min, max }: { min: number; max: number },
): FormValidation => {
  if (!value.trim()) {
    return requiredFieldError()
  }
  const number = parseDecimal(value)
  if (!Number.isFinite(number) || number < min || number > max) {
    return error('projectForm:errorNumberRange', { min, max })
  }
  return validResult
}

export const latitudeValidation = (latitude: string): FormValidation =>
  numberInRangeValidation(latitude, validationConstants.latitude)

export const longitudeValidation = (longitude: string): FormValidation =>
  numberInRangeValidation(longitude, validationConstants.longitude)

export const zoomLevelValidation = (zoomLevel: string): FormValidation =>
  numberInRangeValidation(zoomLevel, validationConstants.zoomLevel)

export const hexColorValidation = (color: string): FormValidation => {
  if (!color.trim()) {
    return requiredFieldError()
  }
  return HEX_COLOR_REGEX.test(color.trim()) ? validResult : error('projectForm:errorInvalidColor')
}

export const storeCategoriesValidation = (storeCategoryIds: number[]): FormValidation =>
  storeCategoryIds.length > 0 ? validResult : error('projectForm:errorNoCategorySelected')

export const regionNameValidation = (name: string): FormValidation =>
  requiredMaxLength(name, validationConstants.regionName.max)

export const regionPrefixValidation = (prefix: string): FormValidation =>
  requiredMaxLength(prefix, validationConstants.regionPrefix.max)

export const regionIdentifierValidation = (regionIdentifier: string): FormValidation => {
  if (!regionIdentifier.trim()) {
    return requiredFieldError()
  }
  return REGION_IDENTIFIER_REGEX.test(regionIdentifier.trim())
    ? validResult
    : error('projectForm:errorInvalidRegionIdentifier')
}

export const regionWebsiteValidation = (website: string): FormValidation =>
  httpsUrlValidation(website, validationConstants.regionWebsite.max)

export const textValidation = (label: ProjectTextLabel, text: string): FormValidation => {
  if (!text.trim()) {
    return requiredFieldError()
  }
  if (!multiLineTextLabels.includes(label) && HTML_CHARACTERS_REGEX.test(text)) {
    return error('projectForm:errorHtmlNotAllowed')
  }
  return validResult
}

export const isProjectFormInvalid = (project: ProjectFormData): boolean =>
  [
    projectLabelValidation(project.label),
    httpsUrlValidation(project.adminUiBaseUrl),
    httpsUrlValidation(project.appDownloadLink),
    timeZoneValidation(project.adminTimeZoneDefault),
    latitudeValidation(project.latitude),
    longitudeValidation(project.longitude),
    zoomLevelValidation(project.zoomLevel),
    hexColorValidation(project.primaryLightColor),
    hexColorValidation(project.primaryDarkColor),
    storeCategoriesValidation(project.storeCategoryIds),
    regionNameValidation(project.regionName),
    regionPrefixValidation(project.regionPrefix),
    regionIdentifierValidation(project.regionIdentifier),
    regionWebsiteValidation(project.regionWebsite),
    ...projectTextLabels.map(label => textValidation(label, project.texts[label])),
  ].some(validation => validation.invalid)
