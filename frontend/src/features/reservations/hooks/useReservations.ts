import { useCallback, useEffect, useRef, useState } from 'react'
import {
  checkAvailability as requestAvailability,
  createReservation as submitReservationRequest,
  getCarTypes,
} from '../services/reservationService'
import type {
  AvailabilityResponse,
  CarType,
  CreateReservationRequest,
  ReservationResponse,
} from '../types/reservation.types'

interface UseReservationsResult {
  carTypes: CarType[]
  isLoadingCarTypes: boolean
  carTypesError: string | null
  availability: AvailabilityResponse | null
  isCheckingAvailability: boolean
  availabilityError: string | null
  confirmation: ReservationResponse | null
  isSubmitting: boolean
  reservationError: string | null
  checkAvailability: (request: CreateReservationRequest) => Promise<void>
  createReservation: (request: CreateReservationRequest) => Promise<void>
  clearFeedback: () => void
}

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : 'An unexpected error occurred'
}

export function useReservations(): UseReservationsResult {
  const [carTypes, setCarTypes] = useState<CarType[]>([])
  const [isLoadingCarTypes, setIsLoadingCarTypes] = useState(true)
  const [carTypesError, setCarTypesError] = useState<string | null>(null)
  const [availability, setAvailability] = useState<AvailabilityResponse | null>(null)
  const [isCheckingAvailability, setIsCheckingAvailability] = useState(false)
  const [availabilityError, setAvailabilityError] = useState<string | null>(null)
  const [confirmation, setConfirmation] = useState<ReservationResponse | null>(null)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [reservationError, setReservationError] = useState<string | null>(null)
  const availabilityRequestId = useRef(0)
  const submissionLock = useRef(false)

  useEffect(() => {
    let active = true
    getCarTypes()
      .then((types) => {
        if (active) setCarTypes(types)
      })
      .catch((error: unknown) => {
        if (active) setCarTypesError(errorMessage(error))
      })
      .finally(() => {
        if (active) setIsLoadingCarTypes(false)
      })

    return () => {
      active = false
    }
  }, [])

  const clearFeedback = useCallback(() => {
    availabilityRequestId.current += 1
    setAvailability(null)
    setIsCheckingAvailability(false)
    setAvailabilityError(null)
    setConfirmation(null)
    setReservationError(null)
  }, [])

  const checkAvailability = useCallback(async (request: CreateReservationRequest) => {
    const requestId = ++availabilityRequestId.current
    setIsCheckingAvailability(true)
    setAvailability(null)
    setAvailabilityError(null)
    setConfirmation(null)
    setReservationError(null)

    try {
      const result = await requestAvailability(request)
      if (requestId === availabilityRequestId.current) setAvailability(result)
    } catch (error) {
      if (requestId === availabilityRequestId.current) {
        setAvailabilityError(errorMessage(error))
      }
    } finally {
      if (requestId === availabilityRequestId.current) setIsCheckingAvailability(false)
    }
  }, [])

  const createReservation = useCallback(async (request: CreateReservationRequest) => {
    if (submissionLock.current) return
    submissionLock.current = true
    setIsSubmitting(true)
    setReservationError(null)

    try {
      const result = await submitReservationRequest(request)
      setConfirmation(result)
      setAvailability(null)
    } catch (error) {
      setReservationError(errorMessage(error))
    } finally {
      submissionLock.current = false
      setIsSubmitting(false)
    }
  }, [])

  return {
    carTypes,
    isLoadingCarTypes,
    carTypesError,
    availability,
    isCheckingAvailability,
    availabilityError,
    confirmation,
    isSubmitting,
    reservationError,
    checkAvailability,
    createReservation,
    clearFeedback,
  }
}
