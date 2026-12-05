import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { ReservationPage } from './ReservationPage'
import {
  checkAvailability,
  createReservation,
  getCarTypes,
} from '../features/reservations/services/reservationService'

vi.mock('../features/reservations/services/reservationService', () => ({
  checkAvailability: vi.fn(),
  createReservation: vi.fn(),
  getCarTypes: vi.fn(),
}))

const available = {
  carType: 'SUV' as const,
  available: true,
  availableCount: 2,
  start: '2026-12-10T10:00:00',
  end: '2026-12-13T10:00:00',
}

const reservation = {
  reservationId: 'reservation-123',
  carType: 'SUV' as const,
  start: available.start,
  end: available.end,
  status: 'CONFIRMED' as const,
}

async function fillValidForm(user: ReturnType<typeof userEvent.setup>) {
  await user.selectOptions(await screen.findByLabelText('Vehicle type'), 'SUV')
  await user.type(screen.getByLabelText('Pick-up date'), '2026-12-10')
  await user.type(screen.getByLabelText('Pick-up time'), '10:00')
  await user.clear(screen.getByLabelText(/Rental duration/))
  await user.type(screen.getByLabelText(/Rental duration/), '3')
}

describe('ReservationPage', () => {
  beforeEach(() => {
    vi.mocked(getCarTypes).mockResolvedValue(['SEDAN', 'SUV', 'VAN'])
    vi.mocked(checkAvailability).mockResolvedValue(available)
    vi.mocked(createReservation).mockResolvedValue(reservation)
  })

  it('renders the reservation form and supported car types', async () => {
    render(<ReservationPage />)

    expect(screen.getByRole('heading', { name: 'Find the right ride.' })).toBeInTheDocument()
    expect(await screen.findByRole('option', { name: 'Sedan' })).toBeInTheDocument()
    expect(screen.getByRole('option', { name: 'SUV' })).toBeInTheDocument()
    expect(screen.getByRole('option', { name: 'Van' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Reserve vehicle' })).toBeDisabled()
  })

  it('checks availability and confirms a reservation', async () => {
    const user = userEvent.setup()
    render(<ReservationPage />)
    await fillValidForm(user)

    await user.click(screen.getByRole('button', { name: 'Check availability' }))
    expect(await screen.findByText('2 suv cars available')).toBeInTheDocument()
    expect(checkAvailability).toHaveBeenCalledWith({
      carType: 'SUV',
      start: '2026-12-10T10:00:00',
      days: 3,
    })

    await user.click(screen.getByRole('button', { name: 'Reserve vehicle' }))
    expect(await screen.findByText('reservation-123')).toBeInTheDocument()
    expect(createReservation).toHaveBeenCalledWith({
      carType: 'SUV',
      start: '2026-12-10T10:00:00',
      days: 3,
    })
  })

  it('shows when the requested car type is unavailable', async () => {
    const user = userEvent.setup()
    vi.mocked(checkAvailability).mockResolvedValue({
      ...available,
      available: false,
      availableCount: 0,
    })
    render(<ReservationPage />)
    await fillValidForm(user)

    await user.click(screen.getByRole('button', { name: 'Check availability' }))
    expect(await screen.findByText('No suv cars available')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Reserve vehicle' })).toBeDisabled()
  })

  it('displays reservation conflicts returned by the backend', async () => {
    const user = userEvent.setup()
    vi.mocked(createReservation).mockRejectedValue(new Error('No SUV is available for that period'))
    render(<ReservationPage />)
    await fillValidForm(user)
    await user.click(screen.getByRole('button', { name: 'Check availability' }))
    await screen.findByText('2 suv cars available')

    await user.click(screen.getByRole('button', { name: 'Reserve vehicle' }))

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'No SUV is available for that period',
    )
  })

  it('clears stale availability when the request changes', async () => {
    const user = userEvent.setup()
    render(<ReservationPage />)
    await fillValidForm(user)
    await user.click(screen.getByRole('button', { name: 'Check availability' }))
    expect(await screen.findByText('2 suv cars available')).toBeInTheDocument()

    await user.clear(screen.getByLabelText(/Rental duration/))
    await user.type(screen.getByLabelText(/Rental duration/), '4')

    expect(screen.queryByText('2 suv cars available')).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Reserve vehicle' })).toBeDisabled()
  })

  it('prevents a second reservation submission while one is pending', async () => {
    const user = userEvent.setup()
    let completeRequest: ((value: typeof reservation) => void) | undefined
    vi.mocked(createReservation).mockImplementation(
      () => new Promise((resolve) => {
        completeRequest = resolve
      }),
    )

    render(<ReservationPage />)
    await fillValidForm(user)
    await user.click(screen.getByRole('button', { name: 'Check availability' }))
    await screen.findByText('2 suv cars available')

    await user.click(screen.getByRole('button', { name: 'Reserve vehicle' }))
    expect(screen.getByRole('button', { name: 'Confirming reservation…' })).toBeDisabled()
    expect(createReservation).toHaveBeenCalledTimes(1)

    completeRequest?.(reservation)
    await waitFor(() => expect(screen.getByText('reservation-123')).toBeInTheDocument())
  })
})
