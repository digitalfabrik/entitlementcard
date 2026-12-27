import { act, fireEvent } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'

import { mockRegion } from '../../../../cards/__mocks__/mockRegion'
import { initializeCard, initializeCardFromCSV } from '../../../../cards/card'
import { config } from '../../../../project-configs/bayern/config'
import { CustomRenderOptions, renderWithOptions } from '../../../../testing/render'
import AddCardsForm from './AddCardsForm'

const mockBaseProvider: CustomRenderOptions = {
  translation: true,
  router: true,
}
describe('AddCardsForm', () => {
  const card = initializeCardFromCSV(config.card, [], [], mockRegion)
  const defaultProps = {
    region: mockRegion,
    cards: [],
    setCards: vi.fn(),
    showAddMoreCardsButton: true,
    updateCard: vi.fn(),
  }

  it('should render add card button when showAddMoreCardsButton is true', () => {
    const { getByText } = renderWithOptions(<AddCardsForm {...defaultProps} />, mockBaseProvider)
    const addButton = getByText('Karte hinzufügen')
    expect(addButton).toBeTruthy()
  })

  it('should not render add card button when showAddMoreCardsButton is false', () => {
    const { queryByText } = renderWithOptions(
      <AddCardsForm {...defaultProps} showAddMoreCardsButton={false} />,
      mockBaseProvider,
    )
    const addButton = queryByText('Karte hinzufügen')
    expect(addButton).toBeNull()
  })

  it('should add new card when clicking add button', () => {
    const { getByText } = renderWithOptions(<AddCardsForm {...defaultProps} />, mockBaseProvider)
    act(() => {
      fireEvent.click(getByText('Karte hinzufügen'))
    })
    expect(defaultProps.setCards).toHaveBeenCalled()
  })

  it('associates each label and remove button with its own card', () => {
    const first = initializeCard(config.card, mockRegion)
    const second = initializeCard(config.card, mockRegion)
    const { getAllByRole, getByRole } = renderWithOptions(
      <AddCardsForm {...defaultProps} cards={[first, second]} />,
      { ...mockBaseProvider, localization: true, projectConfig: config },
    )

    expect(getAllByRole('textbox', { name: 'Name' })).toHaveLength(2)
    const selectors = getAllByRole('combobox', { name: 'Kartentyp' })
    expect(selectors).toHaveLength(2)
    expect(selectors[0].getAttribute('aria-labelledby')).not.toBe(
      selectors[1].getAttribute('aria-labelledby'),
    )
    fireEvent.click(getByRole('button', { name: 'Karte 2 entfernen' }))
    expect(defaultProps.setCards).toHaveBeenCalledWith([first])
  })

  it('should remove card when clicking remove button', () => {
    const { getByRole } = renderWithOptions(<AddCardsForm {...defaultProps} cards={[card]} />, {
      ...mockBaseProvider,
      localization: true,
    })
    act(() => {
      fireEvent.click(getByRole('button', { name: 'Karte 1 entfernen' }))
    })
    expect(defaultProps.setCards).toHaveBeenCalledWith([])
  })
})
