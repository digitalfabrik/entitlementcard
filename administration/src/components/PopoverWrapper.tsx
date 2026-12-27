import { IconButton, Popover } from '@mui/material'
import { ReactElement, useState } from 'react'

type PopoverWrapperProps = {
  icon: ReactElement
  label: string
  children: ReactElement
}

const PopoverWrapper = ({ children, icon, label }: PopoverWrapperProps): ReactElement => {
  const [anchorElement, setAnchorElement] = useState<HTMLButtonElement | null>(null)

  const handleClick = (event: React.MouseEvent<HTMLButtonElement>) => {
    setAnchorElement(event.currentTarget)
  }
  const handleClose = () => {
    setAnchorElement(null)
  }

  return (
    <>
      <Popover
        open={Boolean(anchorElement)}
        anchorEl={anchorElement}
        onClose={handleClose}
        anchorOrigin={{
          vertical: 'bottom',
          horizontal: 'center',
        }}
        transformOrigin={{
          vertical: 'top',
          horizontal: 'center',
        }}
      >
        {children}
      </Popover>
      <IconButton aria-label={label} aria-expanded={Boolean(anchorElement)} onClick={handleClick}>
        {icon}
      </IconButton>
    </>
  )
}

export default PopoverWrapper
