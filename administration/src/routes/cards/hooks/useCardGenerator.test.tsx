import { create } from '@bufbuild/protobuf'
import { act, renderHook } from '@testing-library/react'
import { ReactNode } from 'react'
import { MemoryRouter } from 'react-router'
import { Temporal } from 'temporal-polyfill'
import { Client, Provider as UrqlProvider, cacheExchange } from 'urql'
import { beforeEach, describe, expect, it, vi } from 'vitest'

import { DynamicActivationCodeSchema, StaticVerificationCodeSchema } from '../../../card_pb'
import { generateCardInfo, initializeCard } from '../../../cards/card'
import createCards, { CreateCardsError, CreateCardsResult } from '../../../cards/createCards'
import deleteCards from '../../../cards/deleteCards'
import { PdfError, generatePdf } from '../../../cards/pdf/pdfFactory'
import { ProjectConfig } from '../../../project-configs'
import { config as bayernConfig } from '../../../project-configs/bayern/config'
import { config as nuernbergConfig } from '../../../project-configs/nuernberg/config'
import { AppSnackbarProvider } from '../../../provider/AppSnackbarProvider'
import { ProjectConfigProvider } from '../../../provider/ProjectConfigContext'
import downloadDataUri from '../../../util/downloadDataUri'
import { getTestRegion } from '../../user-settings/__mocks__/Region'
import useCardGenerator from './useCardGenerator'

vi.useFakeTimers({ now: new Date('2025-01-01T00:00:00.000Z') })
vi.mock('../../../cards/pdf/pdfFactory', async importOriginal => ({
  ...(await importOriginal<typeof import('../../../cards/pdf/pdfFactory')>()),
  generatePdf: vi.fn(),
}))
vi.mock('../../../cards/createCards', async importOriginal => ({
  ...(await importOriginal<typeof import('../../../cards/createCards')>()),
  default: vi.fn(),
}))
vi.mock('../../../cards/deleteCards')
vi.mock('../../../util/downloadDataUri')

const enqueueSnackbarMock = vi.fn()
vi.mock('notistack', async importOriginal => ({
  ...(await importOriginal<typeof import('notistack')>()),
  useSnackbar: () => ({
    enqueueSnackbar: enqueueSnackbarMock,
  }),
}))

const wrapper = ({
  children,
  initialRoutes,
  projectConfig,
}: {
  children: ReactNode
  projectConfig: ProjectConfig
  initialRoutes?: string[]
}) => (
  <MemoryRouter initialEntries={initialRoutes}>
    <ProjectConfigProvider projectConfig={projectConfig}>
      <AppSnackbarProvider>
        <UrqlProvider value={new Client({ url: '/graphql', exchanges: [cacheExchange] })}>
          {children}
        </UrqlProvider>
      </AppSnackbarProvider>
    </ProjectConfigProvider>
  </MemoryRouter>
)

const withCustomWrapper =
  (projectConfig: ProjectConfig, initialRoute?: string) =>
  ({ children }: { children: ReactNode }) =>
    wrapper({
      children,
      initialRoutes: initialRoute === undefined ? undefined : [initialRoute],
      projectConfig,
    })

const defaultWrapper = withCustomWrapper(bayernConfig)

describe('useCardGenerator', () => {
  const region = getTestRegion({})

  const cards = [
    initializeCard(bayernConfig.card, region, { fullName: 'Thea Test' }),
    initializeCard(bayernConfig.card, region, { fullName: 'Thea Test' }),
  ]
  const codes: CreateCardsResult[] = [
    {
      dynamicCardInfoHashBase64: 'rS8nukf7S9j8V1j+PZEkBQWlAeM2WUKkmxBHi1k9hRo=',
      dynamicActivationCode: create(DynamicActivationCodeSchema, {
        info: generateCardInfo(cards[0]),
      }),
    },
    {
      dynamicCardInfoHashBase64: 'rS8nukf7S9j8V1j+PZEkBQWlAeM2WUKkmxBHi1k9hRo=',
      dynamicActivationCode: create(DynamicActivationCodeSchema, {
        info: generateCardInfo(cards[1]),
      }),
      staticCardInfoHashBase64: 'rS8nukf7S9j8V1j+PZEkBQWlAeM2WUKkmxBHi1k9hRo=',
      staticVerificationCode: create(StaticVerificationCodeSchema, {
        info: generateCardInfo(cards[1]),
      }),
    },
  ]

  beforeEach(vi.resetAllMocks)

  it('should successfully create multiple cards', async () => {
    vi.mocked(createCards).mockReturnValueOnce(Promise.resolve(codes))
    const { result } = renderHook(() => useCardGenerator({ region }), { wrapper: defaultWrapper })
    act(() => result.current.setCards(cards))

    expect(result.current.cards).toEqual(cards)
    await act(async () => {
      await result.current.generateCardsPdf()
    })

    expect(enqueueSnackbarMock).not.toHaveBeenCalled()
    expect(createCards).toHaveBeenCalled()
    expect(downloadDataUri).toHaveBeenCalled()
    expect(result.current.cardGenerationStep).toBe('finished')
    expect(result.current.cards).toEqual([])
  })

  it('should show error message for failed card generation', async () => {
    vi.mocked(createCards).mockImplementation(() => {
      throw new CreateCardsError('error')
    })

    const { result } = renderHook(() => useCardGenerator({ region }), { wrapper: defaultWrapper })

    act(() => result.current.setCards(cards))

    expect(result.current.cards).toEqual(cards)
    await act(async () => {
      await result.current.generateCardsPdf()
    })

    expect(enqueueSnackbarMock).toHaveBeenCalledWith('error', { variant: 'error' })
    expect(downloadDataUri).not.toHaveBeenCalled()
    expect(result.current.cardGenerationStep).toBe('input')
    expect(result.current.cards).toEqual([])
  })

  it('should show error message and run rollback for failed pdf generation', async () => {
    vi.mocked(createCards).mockReturnValueOnce(Promise.resolve(codes))
    vi.mocked(deleteCards).mockReturnValueOnce(Promise.resolve())
    vi.mocked(generatePdf).mockImplementationOnce(() => {
      throw new PdfError('error')
    })

    const { result } = renderHook(() => useCardGenerator({ region }), { wrapper: defaultWrapper })

    act(() => result.current.setCards(cards))

    expect(result.current.cards).toEqual(cards)
    await act(async () => {
      await result.current.generateCardsPdf()
    })

    expect(enqueueSnackbarMock).toHaveBeenCalledWith(
      expect.anything(),
      expect.objectContaining({ variant: 'error' }),
    )
    expect(deleteCards).toHaveBeenCalled()
    expect(deleteCards).toHaveBeenCalledWith(expect.anything(), region.id, codes)
    expect(downloadDataUri).not.toHaveBeenCalled()
    expect(result.current.cardGenerationStep).toBe('input')
    expect(result.current.cards).toEqual([])
  })

  it('should successfully initialize cards with searchParams for bavaria', async () => {
    vi.mocked(createCards).mockReturnValueOnce(Promise.resolve(codes))
    const { result } = renderHook(() => useCardGenerator({ region }), {
      wrapper: withCustomWrapper(
        bayernConfig,
        '?Name=Thea+Test&Ablaufdatum=26.02.2028&EMail=thea.test%40gmail.com&UserId=12345&applicationIdToMarkAsProcessed=1',
      ),
    })

    expect(result.current.cards).toEqual([
      {
        expirationDate: Temporal.PlainDate.from({ day: 26, month: 2, year: 2028 }),
        extensions: {
          bavariaCardType: 'Standard',
          regionId: 0,
          email: 'thea.test@gmail.com',
          freinetUserId: '12345',
        },
        fullName: 'Thea Test',
        id: expect.any(Number),
      },
    ])
  })

  it('should successfully initialize cards with searchParams for nuernberg', async () => {
    vi.mocked(createCards).mockReturnValueOnce(Promise.resolve(codes))
    const { result } = renderHook(() => useCardGenerator({ region }), {
      wrapper: withCustomWrapper(
        nuernbergConfig,
        '?Name=Thea+Test&Ablaufdatum=03.3.2026&Geburtsdatum=01.01.2000&Passnummer=12345678&Pass-ID=123&Adresszeile+1=Teststraße+3&Adresszeile+2=EG+Rechts&PLZ=86111&Ort=Musterstadt&Startdatum=01.05.2025',
      ),
    })

    expect(result.current.cards).toEqual([
      {
        expirationDate: Temporal.PlainDate.from({ day: 3, month: 3, year: 2026 }),
        extensions: {
          birthday: Temporal.PlainDate.from({
            day: 1,
            month: 1,
            year: 2000,
          }),
          addressLine1: 'Teststraße 3',
          addressLine2: 'EG Rechts',
          addressLocation: 'Musterstadt',
          addressPlz: '86111',
          nuernbergPassId: 123,
          regionId: 0,
          startDay: Temporal.PlainDate.from({ day: 1, month: 5, year: 2025 }),
        },
        fullName: 'Thea Test',
        id: expect.any(Number),
      },
    ])
  })
})
