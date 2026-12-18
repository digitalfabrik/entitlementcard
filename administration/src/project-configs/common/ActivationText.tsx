import { Button, Link, Typography } from '@mui/material'
import { ReactElement } from 'react'
import { Trans, useTranslation } from 'react-i18next'

export const ActivationText = ({
  applicationName,
  downloadLink,
  deepLink,
}: {
  applicationName: string
  downloadLink: string
  deepLink: string
}): ReactElement => {
  const { t } = useTranslation('activation')

  return (
    <div>
      <Typography variant='h6' sx={{ marginBottom: 1 }}>
        {t('headline')}
      </Typography>
      <Typography component='span'>
        <Trans i18nKey='activation:description' values={{ applicationName }} /> <br />{' '}
        <Button href={deepLink} variant='contained' sx={{ mt: 1.5 }} color='primary'>
          {t('activateButton')}
        </Button>
        <br /> <br />
        <b>{t('steps')}</b>
      </Typography>
      <Typography component='ol'>
        <Typography component='li'>
          <Trans i18nKey='activation:downloadApp' values={{ applicationName }} />
        </Typography>
        <Typography component='li'>
          {' '}
          {t('openOnMobileDevice')}
          <br />
          <Link href={downloadLink} target='_blank' rel='noreferrer'>
            {downloadLink}
          </Link>
        </Typography>
        <Typography component='li'>{t('explanation')} </Typography>
      </Typography>
    </div>
  )
}
