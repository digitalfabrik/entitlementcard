import { describe, expect, it } from 'vitest'

import { ProjectTextLabel } from '../../../../graphql'
import {
  ProjectFormData,
  initialProjectFormData,
  plainTextLabels,
  projectTextLabels,
} from '../../types'
import {
  hexColorValidation,
  httpsUrlValidation,
  isProjectFormInvalid,
  latitudeValidation,
  longitudeValidation,
  parseDecimal,
  projectLabelValidation,
  regionIdentifierValidation,
  regionNameValidation,
  regionPrefixValidation,
  regionWebsiteValidation,
  storeCategoriesValidation,
  textValidation,
  timeZoneValidation,
  zoomLevelValidation,
} from './validation'

describe('Project Form Validation', () => {
  describe('projectLabelValidation', () => {
    it.each(['hof.sozialpass.app', 'bad-kissingen.sozialpass.app', 'test.app'])(
      'should accept the valid label %s',
      label => {
        expect(projectLabelValidation(label).invalid).toBe(false)
      },
    )

    it.each(['', '   ', 'hof', 'Hof.sozialpass.app', 'hof sozialpass.app', '-hof.app', 'hof..app'])(
      'should reject the invalid label "%s"',
      label => {
        const result = projectLabelValidation(label)
        expect(result.invalid).toBe(true)
        expect(result.message).not.toBeNull()
      },
    )

    it('should reject a label exceeding the max length', () => {
      expect(projectLabelValidation(`${'a'.repeat(47)}.app`).invalid).toBe(true)
    })
  })

  describe('httpsUrlValidation', () => {
    it('should accept a https url', () => {
      expect(httpsUrlValidation('https://hof.sozialpass.app').invalid).toBe(false)
    })

    it.each(['', 'http://hof.sozialpass.app', 'hof.sozialpass.app', 'no url'])(
      'should reject "%s"',
      url => {
        expect(httpsUrlValidation(url).invalid).toBe(true)
      },
    )
  })

  describe('timeZoneValidation', () => {
    it('should accept Europe/Berlin', () => {
      expect(timeZoneValidation('Europe/Berlin').invalid).toBe(false)
    })

    it.each(['', 'Europe/Nowhere', '+01:00'])('should reject "%s"', timeZone => {
      expect(timeZoneValidation(timeZone).invalid).toBe(true)
    })
  })

  describe('map validations', () => {
    it('should parse decimals with comma and dot', () => {
      expect(parseDecimal('49,45')).toBe(49.45)
      expect(parseDecimal(' 11.08 ')).toBe(11.08)
    })

    it('should accept coordinates and zoom levels within range', () => {
      expect(latitudeValidation('-90').invalid).toBe(false)
      expect(latitudeValidation('49,45').invalid).toBe(false)
      expect(longitudeValidation('180').invalid).toBe(false)
      expect(zoomLevelValidation('4').invalid).toBe(false)
      expect(zoomLevelValidation('18').invalid).toBe(false)
    })

    it('should reject empty values, non numbers and values out of range', () => {
      expect(latitudeValidation('').invalid).toBe(true)
      expect(latitudeValidation('abc').invalid).toBe(true)
      expect(latitudeValidation('90.1').invalid).toBe(true)
      expect(longitudeValidation('-180.1').invalid).toBe(true)
      expect(zoomLevelValidation('3.9').invalid).toBe(true)
      expect(zoomLevelValidation('19').invalid).toBe(true)
    })
  })

  describe('hexColorValidation', () => {
    it.each(['#D88C51', '#f9b787'])('should accept the color %s', color => {
      expect(hexColorValidation(color).invalid).toBe(false)
    })

    it.each(['', 'D88C51', '#D88C5', '#D88C51FF', '#GGGGGG'])('should reject "%s"', color => {
      expect(hexColorValidation(color).invalid).toBe(true)
    })
  })

  describe('storeCategoriesValidation', () => {
    it('should require at least one category', () => {
      expect(storeCategoriesValidation([]).invalid).toBe(true)
      expect(storeCategoriesValidation([1]).invalid).toBe(false)
    })
  })

  describe('region validations', () => {
    it('should require name and prefix within max length', () => {
      expect(regionNameValidation('Hof').invalid).toBe(false)
      expect(regionNameValidation(' ').invalid).toBe(true)
      expect(regionNameValidation('a'.repeat(101)).invalid).toBe(true)
      expect(regionPrefixValidation('Stadt').invalid).toBe(false)
      expect(regionPrefixValidation('').invalid).toBe(true)
      expect(regionPrefixValidation('a'.repeat(31)).invalid).toBe(true)
    })

    it('should require a region identifier with exactly 5 digits', () => {
      expect(regionIdentifierValidation('09464').invalid).toBe(false)
      expect(regionIdentifierValidation('').invalid).toBe(true)
      expect(regionIdentifierValidation('9464').invalid).toBe(true)
      expect(regionIdentifierValidation('0946a').invalid).toBe(true)
    })

    it('should require a https website within max length', () => {
      expect(regionWebsiteValidation('https://www.hof.de').invalid).toBe(false)
      expect(regionWebsiteValidation('http://www.hof.de').invalid).toBe(true)
      expect(regionWebsiteValidation(`https://${'a'.repeat(400)}.de`).invalid).toBe(true)
    })
  })

  describe('textValidation', () => {
    it('should require a non blank text', () => {
      expect(textValidation(ProjectTextLabel.DisclaimerContent, '<p>Text</p>').invalid).toBe(false)
      expect(textValidation(ProjectTextLabel.DisclaimerContent, '  ').invalid).toBe(true)
      expect(textValidation(ProjectTextLabel.SenderName, '  ').invalid).toBe(true)
    })

    it.each([
      ProjectTextLabel.ProjectName,
      ProjectTextLabel.DataPrivacyHeadline,
      ProjectTextLabel.SenderName,
    ])('should reject html in the plain text %s', label => {
      expect(textValidation(label, 'Hof-Pass-Verwaltung').invalid).toBe(false)
      expect(textValidation(label, '<b>Hof</b>').invalid).toBe(true)
    })
  })

  describe('isProjectFormInvalid', () => {
    const createValidProject = (): ProjectFormData => ({
      ...initialProjectFormData(),
      label: 'hof.sozialpass.app',
      adminUiBaseUrl: 'https://hof.sozialpass.app',
      appDownloadLink: 'https://download.sozialpass.app',
      latitude: '50.31',
      longitude: '11.91',
      zoomLevel: '10',
      primaryLightColor: '#D88C51',
      primaryDarkColor: '#F9B787',
      storeCategoryIds: [1, 2],
      regionName: 'Hof',
      regionPrefix: 'Stadt',
      regionIdentifier: '09464',
      regionWebsite: 'https://www.hof.de',
      texts: Object.fromEntries(
        projectTextLabels.map(label => [
          label,
          plainTextLabels.includes(label) ? label : `<p>${label}</p>`,
        ]),
      ) as Record<ProjectTextLabel, string>,
    })

    it('should return false for a valid project', () => {
      expect(isProjectFormInvalid(createValidProject())).toBe(false)
    })

    it('should return true for the initial form data', () => {
      expect(isProjectFormInvalid(initialProjectFormData())).toBe(true)
    })

    it('should return true if a single field is invalid', () => {
      expect(isProjectFormInvalid({ ...createValidProject(), regionIdentifier: '123' })).toBe(true)
    })

    it('should return true if a text is missing', () => {
      const project = createValidProject()
      expect(
        isProjectFormInvalid({
          ...project,
          texts: { ...project.texts, [ProjectTextLabel.SenderSignature]: '' },
        }),
      ).toBe(true)
    })
  })
})
