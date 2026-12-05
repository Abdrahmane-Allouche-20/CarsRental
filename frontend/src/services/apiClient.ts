import type { ApiErrorResponse } from '../features/reservations/types/reservation.types'

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api')
  .replace(/\/+$/, '')

export class ApiRequestError extends Error {
  readonly status?: number
  readonly details: Record<string, string>

  constructor(
    message: string,
    status?: number,
    details: Record<string, string> = {},
  ) {
    super(message)
    this.name = 'ApiRequestError'
    this.status = status
    this.details = details
  }
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  let response: Response
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers: {
        ...(options.body ? { 'Content-Type': 'application/json' } : {}),
        ...options.headers,
      },
    })
  } catch (error) {
    const reason = error instanceof Error ? `: ${error.message}` : ''
    throw new ApiRequestError(`Unable to reach the car rental service${reason}`)
  }

  const body: unknown = await response.json()
  if (!response.ok) {
    const payload = isApiErrorResponse(body) ? body : undefined
    throw new ApiRequestError(
      payload?.message ?? `Request failed with status ${response.status}`,
      response.status,
      payload?.details,
    )
  }

  return body as T
}

function isApiErrorResponse(value: unknown): value is ApiErrorResponse {
  return (
    typeof value === 'object'
    && value !== null
    && 'message' in value
    && typeof value.message === 'string'
    && 'details' in value
    && typeof value.details === 'object'
    && value.details !== null
  )
}
