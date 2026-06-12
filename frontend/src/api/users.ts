import { API_URL } from './client'
import { ApiError } from './auth'

export interface ProfileResponse {
  userId: string
  email: string
  displayName: string
}

/**
 * PATCH /api/users/me
 * Sends the new display name to the backend.
 * The token is required — the endpoint is protected and will 401 without it.
 */
export async function updateProfile(
  token: string,
  displayName: string,
): Promise<ProfileResponse> {
  const res = await fetch(`${API_URL}/api/users/me`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({ displayName }),
  })

  if (!res.ok) {
    const data = await res.json().catch(() => null)
    throw new ApiError(data?.message ?? 'Request failed', res.status)
  }

  return res.json()
}
