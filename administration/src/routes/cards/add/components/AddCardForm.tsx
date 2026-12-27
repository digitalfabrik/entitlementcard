import { Clear } from '@mui/icons-material'
import { CardContent, FormGroup, IconButton, Card as MuiCard, Stack } from '@mui/material'
import { ReactElement, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Temporal } from 'temporal-polyfill'

import type { Card } from '../../../../cards/card'
import {
  MAX_NAME_LENGTH,
  getExpirationDateErrorMessage,
  getFullNameValidationErrorMessage,
  hasInfiniteLifetime,
  isExpirationDateValid,
  isFullNameValid,
} from '../../../../cards/card'
import { maxCardValidity } from '../../../../cards/constants'
import CardTextField from '../../../../cards/extensions/components/CardTextField'
import CustomDatePicker from '../../../../components/CustomDatePicker'
import ExtensionForms from '../../../../components/ExtensionForms'
import FormAlert from '../../../../components/FormAlert'

const AddCardForm = ({
  card,
  cardNumber,
  onRemove,
  updateCard,
}: {
  card: Card
  cardNumber: number
  updateCard: (card: Partial<Card>) => void
  onRemove: () => void
}): ReactElement => {
  const today = Temporal.Now.plainDateISO()
  const { t } = useTranslation('cards')
  const [interactedValidationDate, setInteractedValidationDate] = useState(false)
  const showValidationDateError = !isExpirationDateValid(card) && interactedValidationDate

  return (
    <MuiCard
      sx={{ width: '400px' }}
      variant='outlined'
      key={card.id}
      role='group'
      aria-label={t('cardNumber', { number: cardNumber })}
    >
      <Stack
        sx={{
          flexDirection: 'row',
          borderBottom: '1px solid rgba(16, 22, 26, 0.15)',
          justifyContent: 'flex-end',
        }}
      >
        <IconButton onClick={onRemove} aria-label={t('removeCard', { number: cardNumber })}>
          <Clear />
        </IconButton>
      </Stack>
      <CardContent>
        <Stack sx={{ gap: 2 }}>
          <CardTextField
            label={t('name')}
            placeholder='Erika Musterfrau'
            autoFocus
            value={card.fullName}
            onChange={fullName => updateCard({ fullName })}
            showError={!isFullNameValid(card)}
            inputProps={{
              inputProps: {
                max: MAX_NAME_LENGTH,
              },
            }}
            errorMessage={getFullNameValidationErrorMessage(card.fullName)}
          />
          {!hasInfiniteLifetime(card) && (
            <FormGroup>
              <CustomDatePicker
                onClose={() => setInteractedValidationDate(true)}
                onBlur={() => setInteractedValidationDate(true)}
                label={t('expirationDate')}
                value={card.expirationDate}
                error={showValidationDateError}
                minDate={today.add({ days: 1 })}
                maxDate={today.add(maxCardValidity)}
                onChange={date => {
                  updateCard({ expirationDate: date })
                }}
              />
              {showValidationDateError && (
                <FormAlert severity='error' errorMessage={getExpirationDateErrorMessage(card)} />
              )}
            </FormGroup>
          )}
          <ExtensionForms card={card} updateCard={updateCard} forceError={false} />
        </Stack>
      </CardContent>
    </MuiCard>
  )
}

export default AddCardForm
