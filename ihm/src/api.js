import keycloak from './keycloak'

export async function api(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...options.headers }
  if (keycloak.authenticated) {
    await keycloak.updateToken(30)
    headers.Authorization = `Bearer ${keycloak.token}`
  }

  const response = await fetch(path, { ...options, headers })
  const text = await response.text()
  let body = null
  try {
    body = text ? JSON.parse(text) : null
  } catch {
    body = null
  }

  if (!response.ok) {
    const error = new Error(body?.message || `Erreur ${response.status}`)
    error.status = response.status
    error.code = body?.code
    throw error
  }
  return body
}
