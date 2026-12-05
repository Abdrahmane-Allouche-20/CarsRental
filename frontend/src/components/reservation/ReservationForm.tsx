import type { FormEvent } from 'react'
import type { CarType, CreateReservationRequest } from '../../features/reservations/types/reservation.types'

export interface ReservationFormValues {
  carType: CarType | ''
  startDate: string
  startTime: string
  days: string
}

interface ReservationFormProps {
  values: ReservationFormValues
  carTypes: CarType[]
  isLoadingCarTypes: boolean
  isCheckingAvailability: boolean
  isSubmitting: boolean
  canReserve: boolean
  onChange: (values: ReservationFormValues) => void
  onCheckAvailability: (request: CreateReservationRequest) => void
  onReserve: (request: CreateReservationRequest) => void
}

export function ReservationForm({
  values,
  carTypes,
  isLoadingCarTypes,
  isCheckingAvailability,
  isSubmitting,
  canReserve,
  onChange,
  onCheckAvailability,
  onReserve,
}: ReservationFormProps) {
  const days = Number(values.days)
  const isValid = Boolean(
    values.carType
    && values.startDate
    && values.startTime
    && Number.isSafeInteger(days)
    && days > 0,
  )

  function toRequest(): CreateReservationRequest | null {
    if (!isValid || !values.carType) return null
    return {
      carType: values.carType,
      start: `${values.startDate}T${values.startTime}:00`,
      days,
    }
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const request = toRequest()
    if (request && canReserve && !isSubmitting) onReserve(request)
  }

  function handleAvailabilityCheck() {
    const request = toRequest()
    if (request && !isCheckingAvailability && !isSubmitting) {
      onCheckAvailability(request)
    }
  }

  return (
    <form className="reservation-form" onSubmit={handleSubmit}>
      <div className="field-grid">
        <label className="field field-full">
          <span>Vehicle type</span>
          <select
            required
            value={values.carType}
            disabled={isLoadingCarTypes || carTypes.length === 0 || isSubmitting}
            onChange={(event) => onChange({
              ...values,
              carType: event.target.value as CarType | '',
            })}
          >
            <option value="">
              {isLoadingCarTypes ? 'Loading vehicle types…' : 'Choose a vehicle'}
            </option>
            {carTypes.map((type) => (
              <option key={type} value={type}>
                {type === 'SUV' ? 'SUV' : `${type[0]}${type.slice(1).toLowerCase()}`}
              </option>
            ))}
          </select>
        </label>

        <label className="field">
          <span>Pick-up date</span>
          <input
            type="date"
            required
            disabled={isSubmitting}
            value={values.startDate}
            onChange={(event) => onChange({ ...values, startDate: event.target.value })}
          />
        </label>

        <label className="field">
          <span>Pick-up time</span>
          <input
            type="time"
            required
            disabled={isSubmitting}
            value={values.startTime}
            onChange={(event) => onChange({ ...values, startTime: event.target.value })}
          />
        </label>

        <label className="field field-full" htmlFor="rental-duration">
          <span>Rental duration</span>
          <div className="duration-input">
            <input
              id="rental-duration"
              type="number"
              min="1"
              step="1"
              required
              disabled={isSubmitting}
              value={values.days}
              onChange={(event) => onChange({ ...values, days: event.target.value })}
            />
            <span>days</span>
          </div>
        </label>
      </div>

      <div className="form-actions">
        <button
          className="button button-secondary"
          type="button"
          disabled={!isValid || isCheckingAvailability || isSubmitting}
          onClick={handleAvailabilityCheck}
        >
          {isCheckingAvailability ? 'Checking availability…' : 'Check availability'}
        </button>
        <button
          className="button button-primary"
          type="submit"
          disabled={!isValid || !canReserve || isSubmitting || isCheckingAvailability}
        >
          {isSubmitting ? 'Confirming reservation…' : 'Reserve vehicle'}
        </button>
      </div>
    </form>
  )
}
