import { Box, Link, SxProps } from '@mui/material'
import { DataGrid } from '@mui/x-data-grid'
import { ReactElement } from 'react'
import { useTranslation } from 'react-i18next'

import { GetProjectsQuery } from '../../../graphql'

export type ProjectsData = GetProjectsQuery['projects'][number]

const customToolBarStyles: SxProps = {
  '.MuiButtonBase-root': {
    '&[aria-label="Exportieren"], &[aria-label="Filter"], &[aria-label="Spalten"]': {
      display: 'none',
    },
  },
  '.MuiDataGrid-toolbar': { '.MuiDivider-vertical': { display: 'none' } },
}

const ProjectsListTable = ({ data }: { data: readonly ProjectsData[] }): ReactElement => {
  const { t } = useTranslation('projects')

  return (
    <Box sx={{ height: '75vh', width: '100%' }}>
      <DataGrid
        rows={data}
        getRowId={row => row.label}
        showToolbar
        sx={{
          '.MuiTablePagination-selectLabel': { m: 0 },
          '.MuiTablePagination-displayedRows': { m: 0 },
          ...customToolBarStyles,
        }}
        initialState={{
          pagination: {
            paginationModel: { pageSize: 25 },
          },
          sorting: {
            sortModel: [{ field: 'label', sort: 'asc' }],
          },
        }}
        disableRowSelectionOnClick
        disableColumnMenu
        columns={[
          {
            field: 'label',
            headerName: t('projectsListColumnLabel'),
            width: 300,
          },
          {
            field: 'type',
            headerName: t('projectsListColumnType'),
            width: 200,
            valueGetter: (_, row: ProjectsData) => t(`projectForm:types.${row.type}`),
          },
          {
            field: 'state',
            headerName: t('projectsListColumnState'),
            width: 150,
            valueGetter: (_, row: ProjectsData) => t(`projectForm:states.${row.state}`),
          },
          {
            field: 'adminUiBaseUrl',
            headerName: t('projectsListColumnUrl'),
            width: 300,
            renderCell: ({ row }) =>
              row.adminUiBaseUrl ? (
                <Link href={row.adminUiBaseUrl} target='_blank' rel='noreferrer'>
                  {row.adminUiBaseUrl}
                </Link>
              ) : (
                '-'
              ),
          },
        ]}
      />
    </Box>
  )
}

export default ProjectsListTable
