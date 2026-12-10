const API_URL = import.meta.env.VITE_API_URL

// small wrapper around fetch, credentials: 'include' sends the session cookie to spring
export async function api(path, options = {}) {
  const res = await fetch(API_URL + path, {
    credentials: 'include',
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })

  if (!res.ok) {
    let message = 'Request failed (' + res.status + ')'
    try {
      const body = await res.json()
      if (body.detail) message = body.detail
      else if (body.message) message = body.message
    } catch {
      // response had no json body
    }
    const error = new Error(message)
    error.status = res.status
    throw error
  }

  if (res.status === 204) return null
  return res.json()
}
