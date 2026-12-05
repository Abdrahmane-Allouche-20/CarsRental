import { useState } from 'react'
import { AvailabilityStatus } from '../components/reservation/AvailabilityStatus'
import { ReservationConfirmation } from '../components/reservation/ReservationConfirmation'
import {
  ReservationForm,
  type ReservationFormValues,
} from '../components/reservation/ReservationForm'
import { useReservations } from '../features/reservations/hooks/useReservations'
import type { CreateReservationRequest } from '../features/reservations/types/reservation.types'

const INITIAL_VALUES: ReservationFormValues = {
  carType: '',
  startDate: '',
  startTime: '',
  days: '1',
}

export function ReservationPage() {
  const [values, setValues] = useState(INITIAL_VALUES)
  const reservations = useReservations()

  function updateValues(nextValues: ReservationFormValues) {
    setValues(nextValues)
    reservations.clearFeedback()
  }

  function checkAvailability(request: CreateReservationRequest) {
    void reservations.checkAvailability(request)
  }

  function reserve(request: CreateReservationRequest) {
    void reservations.createReservation(request)
  }

  const canReserve = Boolean(reservations.availability?.available)

  return (
    <main className="page-shell">
      <header className="topbar">
        <a className="brand" href="/" aria-label="Northstar rentals home">
          <span className="brand-mark" aria-hidden="true">N</span>
          <span>northstar<span className="brand-light"> rentals</span></span>
        </a>
        <span className="topbar-note">A better way to get there</span>
      </header>

      <section className="hero">
        <p className="eyebrow">Your next trip starts here</p>
        <h1>Find the right ride.</h1>
        <p className="hero-copy">
          Choose your vehicle and travel dates. We’ll check availability for you.
        </p>
      </section>

      <section className="reservation-card" aria-labelledby="reservation-heading">
        <div className="card-heading">
          <div>
            <p className="eyebrow">Plan your rental</p>
            <h2 id="reservation-heading">Reserve a vehicle</h2>
          </div>
          <span className="capacity-note">10 vehicles across 3 categories</span>
        </div>

        {reservations.carTypesError && (
          <p className="feedback feedback-error" role="alert">
            Could not load vehicle types: {reservations.carTypesError}
          </p>
        )}

        <ReservationForm
          values={values}
          carTypes={reservations.carTypes}
          isLoadingCarTypes={reservations.isLoadingCarTypes}
          isCheckingAvailability={reservations.isCheckingAvailability}
          isSubmitting={reservations.isSubmitting}
          canReserve={canReserve}
          onChange={updateValues}
          onCheckAvailability={checkAvailability}
          onReserve={reserve}
        />

        {reservations.availabilityError && (
          <p className="feedback feedback-error" role="alert">
            {reservations.availabilityError}
          </p>
        )}
        {reservations.availability && (
          <AvailabilityStatus availability={reservations.availability} />
        )}
        {reservations.reservationError && (
          <p className="feedback feedback-error" role="alert">
            {reservations.reservationError}
          </p>
        )}
      </section>

      {reservations.confirmation && (
        <ReservationConfirmation reservation={reservations.confirmation} />
      )}

      <footer className="page-footer">
        Availability is confirmed by the rental service when you submit your reservation.
      </footer>
    </main>
  )
}
