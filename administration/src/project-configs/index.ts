import { Color } from '@cantoo/pdf-lib'
import { PaletteOptions } from '@mui/material'
import {
  BAYERN_PRODUCTION_ID,
  BAYERN_STAGING_ID,
  KOBLENZ_PRODUCTION_ID,
  KOBLENZ_STAGING_ID,
  NUERNBERG_PRODUCTION_ID,
  NUERNBERG_STAGING_ID,
} from 'build-configs'
import { TFunction } from 'i18next'
import { ComponentType, ReactElement } from 'react'
import { Temporal } from 'temporal-polyfill'

import { type CardInfo } from '../card_pb'
import type { Card } from '../cards/card'
import type { CreateCardsResult } from '../cards/createCards'
import type { Extension } from '../cards/extensions/extensions'
import type { JsonField } from '../components/JsonFieldView'
import { type Region } from '../graphql'
import type { ActivityLogEntryType } from '../routes/activity-log/utils/activityLog'
import { LOCAL_STORAGE_PROJECT_KEY } from '../util/getBuildConfig'
import { config as bayernConfig } from './bayern/config'
import { config as koblenzConfig } from './koblenz/config'
import { config as nuernbergConfig } from './nuernberg/config'
import { config as showcaseConfig } from './showcase/config'

export type ProjectConfig = {
  activation?: {
    activationText: (
      /**
       * Always called with {ProjectConfig.name}
       */
      applicationName: string,

      /**
       * Always called with {ProjectConfig.downloadLink}
       */
      downloadLink: string,

      /**
       * Always called with {src/cards/getCustomDeepLinkFromActivationCode.ts#getCustomSchemeDeepLinkFromCode}
       */
      deepLink: string,
      t: TFunction,
    ) => ReactElement
    /**
     * TODO Load from `project.appDownloadLink`
     */
    downloadLink: string
  }

  /**
   * TODO Load from `project.adminActivityLogConfig`
   */
  activityLogConfig?: ActivityLogConfig

  applicationFeature?: {
    applicationJsonToPersonalData: (
      json: JsonField<'Array'>,
    ) => { forenames?: string; surname?: string } | null
    applicationJsonToCardQuery: (json: JsonField<'Array'>) => string | null

    /**
     * TODO Load from `project config.adminApiRemoteAccess`
     */
    applicationUsableWithApiToken: boolean

    /**
     * TODO Load from `project config.adminApplicationCsvExport`
     */
    csvExport: boolean
  }

  /**
   * TODO Load from `project.adminCardConfig`
   */
  card: CardConfig

  /**
   * TODO Load from `project.adminCardCreation`
   */
  cardCreation: boolean

  /**
   * TODO Load from `project.adminCardStatistics`
   */
  cardStatistics: CardStatistics

  /** Color palette for the admin */
  colorPalette: PaletteOptions

  csvExport:
    | {
        enabled: true
        csvHeader: string[]
        buildCsvLine: (createCardsResult: CreateCardsResult, card: Card) => string
      }
    | {
        enabled: false
      }

  /**
   * TODO Redundant with `project.sharedDataPrivacyContent`
   */
  dataPrivacyAdditionalBaseContent?: () => ReactElement

  /**
   * TODO Load from `project.sharedDataPrivacyContent`
   */
  dataPrivacyContent: () => ReactElement

  /**
   * TODO Load from `project.sharedDataPrivacyHeadline`
   */
  dataPrivacyHeadline: string

  /**
   * The default timezone for interpreting under-specified time/date data
   *
   * TODO Load from `project.adminTimeZoneDefault`
   */
  defaultTimezone: string

  /**
   * TODO Load from `project.adminFreinetCsvImportEnabled`
   */
  freinetEnabled: boolean

  /** Supported admin locales */
  locales: string[]

  /**
   * TODO Load from `projectConfig.uiName`
   */
  name: string

  /** PDF render config */
  pdf: PdfConfig

  /**
   * TODO Re-evaluate the need for this
   */
  projectId: string

  /**
   * TODO Load from `project.sharedPublisherText`
   */
  publisherText: string

  /**
   * TODO Load from `project.adminCardSelfService`
   */
  selfServiceEnabled: boolean

  /**
   * TODO Load from `project.adminCardExtensionsConfig`
   */
  showBirthdayExtensionHint: boolean

  /**
   * TODO Load from `project config.adminStaticQrCode`
   */
  staticQrCodesEnabled: boolean

  /**
   * TODO Load from `project.adminStoreManagement`
   */
  storesManagement: StoresManagementConfig

  /**
   * TODO Load from `project.adminUserImportApi`
   */
  userImportApiEnabled: boolean
}

/**
 * For referencing embedded fonts, use a string, for downloading fonts use an URL.
 */
export type PdfFontReference = string | URL | undefined | null

export type PdfConfig = {
  title: string
  templatePath: string
  issuer: string
  customFont?: PdfFontReference
  customBoldFont?: PdfFontReference
  elements?: {
    staticVerificationQrCodes?: PdfQrCodeElementProps[]
    dynamicActivationQrCodes: PdfQrCodeElementProps[]
    text: PdfTextElementProps[]
    form?: PdfFormElementProps[]
    deepLinkArea?: PdfLinkAreaProps
  }
}

type Coordinates = {
  x: number
  y: number
}

export type PdfQrCodeElementProps = {
  size: number
} & Coordinates

export type FormConfig = {
  name: string
  text: string
}

export type PdfFormElementProps = {
  createFormFields: (pageIndex: number, info: CardInfo, card: Card) => FormConfig[]
  fontSize: number
  width: number
} & Coordinates

export type PdfLinkAreaProps = {
  size: number
} & Coordinates

export type PdfTextElementProps = {
  bold?: boolean
  maxWidth?: number | undefined
  fontSize: number
  textAlign?: 'left' | 'right' | 'center'
  spacing?: number
  angle?: number | undefined
  color?: Color
  infoToText: (info: InfoParams) => string
} & Coordinates

export type ActivityLogConfig = {
  columnNames: string[]
  renderLogEntry: ComponentType<{ logEntry: ActivityLogEntryType }>
}

export type InfoParams = {
  info: CardInfo
  card: Card
  cardInfoHash: string
  region?: Pick<Region, 'id' | 'name' | 'prefix'>
}

// eslint-disable-next-line @typescript-eslint/no-explicit-any
export type CardConfig<T extends readonly Extension<any>[] = readonly Extension<any>[]> = {
  /**
   * TODO Load from `project.adminCardCvsImportConfig.defaultNameColumnName`
   */
  nameColumnName: string
  /**
   * TODO Load from `project.adminCardCvsImportConfig.defaultExpiryColumnName`
   */
  expiryColumnName: string
  /**
   * TODO Load from `project.adminCardCvsImportConfig.adminCardExtensionsConfig`
   */
  extensionColumnNames: (string | null)[]
  /**
   * TODO Load from `project.adminCardConfig.defaultValidity`
   */
  defaultValidity: Temporal.Duration
  /**
   * TODO Load from `project.adminCvsDefaults.adminCardExtensionsConfig`
   */
  extensions: T
}

/**
 * Move this into admin theme
 */
export type StatisticsTheme = {
  colorCardCreated: string
  colorActivatedCard: string
  colorActivatedBlueCard: string
  colorActivatedGoldenCard: string
}

export type CardStatistics =
  | {
      enabled: true
      /**
       * We ditch this and incorporate it in the admin theme
       */
      theme: StatisticsTheme
    }
  | {
      enabled: false
    }
export type StoresFieldConfig = {
  name: string
  isMandatory: boolean
  isValid: (value: string) => boolean
  columnWidth: number
}

export type StoresManagementConfig =
  | {
      enabled: true
      fields: StoresFieldConfig[]
    }
  | {
      enabled: false
    }

export const getProjectConfig = (hostname: string): ProjectConfig => {
  switch (window.localStorage.getItem(LOCAL_STORAGE_PROJECT_KEY) ?? hostname) {
    case BAYERN_PRODUCTION_ID:
    case BAYERN_STAGING_ID:
      return bayernConfig
    case NUERNBERG_PRODUCTION_ID:
    case NUERNBERG_STAGING_ID:
      return nuernbergConfig
    case KOBLENZ_PRODUCTION_ID:
    case KOBLENZ_STAGING_ID:
      return koblenzConfig
    default:
      console.debug('Falling back to showcase.')
      return showcaseConfig
  }
}
