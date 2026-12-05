import { apiRequest } from '../../../services/apiClient'
import type {
  AvailabilityResponse,
  CarType,
  CreateReservationRequest,
  ReservationResponse,
} from '../types/reservation.types'

export function getCarTypes(): Promise<CarType[]> {
  return apiRequest<CarType[]>('/cars/types')
}

export function checkAvailability(
  request: CreateReservationRequest,
): Promise<AvailabilityResponse> {
  const params = new URLSearchParams({
    carType: request.carType,
    start: request.start,
    days: String(request.days),
  })
  return apiRequest<AvailabilityResponse>(`/availability?${params.toString()}`)
}

export function createReservation(
  request: CreateReservationRequest,
): Promise<ReservationResponse> {
  return apiRequest<ReservationResponse>('/reservations', {
    method: 'POST',
    body: JSON.stringify(request),
  })
}
