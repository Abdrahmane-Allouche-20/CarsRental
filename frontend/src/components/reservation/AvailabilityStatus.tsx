import type { AvailabilityResponse } from '../../features/reservations/types/reservation.types'

interface AvailabilityStatusProps {
  availability: AvailabilityResponse
}

export function AvailabilityStatus({ availability }: AvailabilityStatusProps) {
  return (
    <div
      className={`availability-result ${availability.available ? 'is-available' : 'is-unavailable'}`}
      role="status"
      aria-live="polite"
    >
      <span className="availability-indicator" aria-hidden="true" />
      <div>
        <strong>
          {availability.available
            ? `${availability.availableCount} ${availability.carType.toLowerCase()} car${availability.availableCount === 1 ? '' : 's'} available`
            : `No ${availability.carType.toLowerCase()} cars available`}
        </strong>
        <p>
          {availability.start.replace('T', ' ')}
          {' — '}
          {availability.end.replace('T', ' ')}
        </p>
      </div>
    </div>
  )
}
