import { describe, expect, it, vi } from 'vitest'

import { ApplicationStatus } from '../../../graphql'
import { renderWithOptions } from '../../../testing/render'
import { barItems } from '../ApplicationsOverview'
import type { Application } from '../types/types'
import ApplicationStatusBar from './ApplicationStatusBar'

const applications: Application[] = [
  {
    createdDate: '2024-05-15T09:20:23.350015Z',
    id: 1,
    jsonValue: {
      name: 'application',
      type: 'Array',
      value: [],
    },
    note: 'neu',
    status: ApplicationStatus.Pending,
    verifications: [
      {
        verificationId: 1,
        contactEmailAddress: 'example@test.de',
        organizationName: 'TürAnTürn',
        rejectedDate: null,
        verifiedDate: '2024-05-15T13:54:11.010430Z',
      },
    ],
    statusResolvedDate: null,
    rejectionMessage: null,
  },
  {
    createdDate: '2024-05-15T09:20:23.350015Z',
    id: 2,
    jsonValue: {
      name: 'application',
      type: 'Array',
      value: [],
    },
    note: 'neu',
    status: ApplicationStatus.Pending,
    verifications: [
      {
        verificationId: 2,
        contactEmailAddress: 'example@test.de',
        organizationName: 'TürAnTürn',
        rejectedDate: null,
        verifiedDate: '2024-05-15T13:54:11.010430Z',
      },
    ],
    statusResolvedDate: null,
    rejectionMessage: null,
  },
  {
    createdDate: '2024-05-15T09:20:23.350015Z',
    id: 3,
    jsonValue: {
      name: 'application',
      type: 'Array',
      value: [],
    },
    note: 'test',
    status: ApplicationStatus.Pending,
    verifications: [
      {
        verificationId: 3,
        contactEmailAddress: 'example@test.de',
        organizationName: 'TürAnTürn',
        rejectedDate: null,
        verifiedDate: null,
      },
    ],
    statusResolvedDate: null,
    rejectionMessage: null,
  },
  {
    createdDate: '2024-05-15T09:20:23.350015Z',
    id: 4,
    jsonValue: {
      name: 'application',
      type: 'Array',
      value: [],
    },
    note: 'test',
    status: ApplicationStatus.Withdrawn,
    statusResolvedDate: '2024-05-15T09:20:23.350015Z',
    verifications: [
      {
        verificationId: 4,
        contactEmailAddress: 'example@test.de',
        organizationName: 'TürAnTürn',
        rejectedDate: null,
        verifiedDate: null,
      },
    ],
    rejectionMessage: null,
  },
]

describe('ApplicationStatusBar', () => {
  const setActiveBarItem = vi.fn()

  it('Should show the total count and label the status help button', () => {
    const { getByTestId, getByRole } = renderWithOptions(
      <ApplicationStatusBar
        applications={applications}
        onSetActiveBarItem={setActiveBarItem}
        barItems={Object.values(barItems)}
        activeBarItem={barItems.all}
      />,
      { translation: true },
    )
    expect(
      getByRole('button', { name: 'Welcher Status hat welche Bedeutung?' }),
    ).toBeInTheDocument()
    const allApplicationsCount = getByTestId('status-Alle Anträge-count')
    expect(allApplicationsCount).toHaveTextContent('4')
  })
  it('Should show the correct count for open applications', () => {
    const { getByTestId } = renderWithOptions(
      <ApplicationStatusBar
        applications={applications}
        onSetActiveBarItem={setActiveBarItem}
        barItems={Object.values(barItems)}
        activeBarItem={barItems.open}
      />,
      { translation: true },
    )
    const openApplicationsCount = getByTestId('status-Offen-count')
    expect(openApplicationsCount).toHaveTextContent('1')
  })
  it('Should show the correct count for withdrawn applications', () => {
    const { getByTestId } = renderWithOptions(
      <ApplicationStatusBar
        applications={applications}
        onSetActiveBarItem={setActiveBarItem}
        barItems={Object.values(barItems)}
        activeBarItem={barItems.withdrawn}
      />,
      { translation: true },
    )
    const withdrawnApplicationsCount = getByTestId('status-Zurückgezogen-count')
    expect(withdrawnApplicationsCount).toHaveTextContent('1')
  })
  it('Should show the correct count for rejected applications', () => {
    const { getByTestId } = renderWithOptions(
      <ApplicationStatusBar
        applications={applications}
        onSetActiveBarItem={setActiveBarItem}
        barItems={Object.values(barItems)}
        activeBarItem={barItems.rejected}
      />,
      { translation: true },
    )
    const rejectedApplicationsCount = getByTestId('status-Abgelehnt-count')
    expect(rejectedApplicationsCount).toHaveTextContent('0')
  })
  it('Should show the correct count for accepted applications', () => {
    const { getByTestId } = renderWithOptions(
      <ApplicationStatusBar
        applications={applications}
        onSetActiveBarItem={setActiveBarItem}
        barItems={Object.values(barItems)}
        activeBarItem={barItems.accepted}
      />,
      { translation: true },
    )
    const acceptedApplicationsCount = getByTestId('status-Akzeptiert-count')
    expect(acceptedApplicationsCount).toHaveTextContent('2')
  })
})
