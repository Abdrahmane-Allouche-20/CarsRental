import type { ReservationResponse } from '../../features/reservations/types/reservation.types'

interface ReservationConfirmationProps {
  reservation: ReservationResponse
}

export function ReservationConfirmation({ reservation }: ReservationConfirmationProps) {
  return (
    <section className="confirmation-card" aria-labelledby="confirmation-heading">
      <div className="confirmation-icon" aria-hidden="true">✓</div>
      <div>
        <p className="eyebrow">Reservation confirmed</p>
        <h2 id="confirmation-heading">{reservation.carType.toLowerCase()} reserved</h2>
        <p>
          {reservation.start.replace('T', ' ')}
          {' — '}
          {reservation.end.replace('T', ' ')}
        </p>
        <p className="reservation-reference">
          Confirmation ID <span>{reservation.reservationId}</span>
        </p>
      </div>
    </section>
  )
}
