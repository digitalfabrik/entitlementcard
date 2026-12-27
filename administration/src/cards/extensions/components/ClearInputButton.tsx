import CloseIcon from '@mui/icons-material/Close'
import { IconButton } from '@mui/material'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

type ClearInputButtonProps = {
  viewportSmall: boolean
  onClick: () => void
  input?: string
  label: string
}

const ClearInputButton = ({
  viewportSmall,
  onClick,
  input,
  label,
}: ClearInputButtonProps): ReactElement | null => {
  const { t } = useTranslation('extensions')
  if (!input || input.length === 0) {
    return null
  }
  return (
    <IconButton
      sx={{ height: viewportSmall ? 40 : 30 }}
      onClick={onClick}
      aria-label={t('clearInput', { label })}
    >
      <CloseIcon fontSize={viewportSmall ? 'medium' : 'small'} />
    </IconButton>
  )
}

export default ClearInputButton
