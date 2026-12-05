export const CAR_TYPES = ['SEDAN', 'SUV', 'VAN'] as const

export type CarType = (typeof CAR_TYPES)[number]

export interface AvailabilityResponse {
  carType: CarType
  available: boolean
  availableCount: number
  start: string
  end: string
}

export interface CreateReservationRequest {
  carType: CarType
  start: string
  days: number
}

export interface ReservationResponse {
  reservationId: string
  carType: CarType
  start: string
  end: string
  status: 'CONFIRMED'
}

export interface ApiErrorResponse {
  message: string
  details: Record<string, string>
}
