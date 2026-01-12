import request from '@/utils/request'

export function getBackendOrigin() {
  const baseURL = request?.defaults?.baseURL
  if (!baseURL) return 'http://localhost:8080'
  try {
    return new URL(baseURL).origin
  } catch {
    if (baseURL.startsWith('/')) return window.location.origin
    return 'http://localhost:8080'
  }
}

export function getSwaggerUiUrl() {
  return `${getBackendOrigin()}/swagger-ui.html`
}

export function getDruidUrl() {
  return `${getBackendOrigin()}/druid/index.html`
}

export function getOpenApiUrl() {
  return `${getBackendOrigin()}/v3/api-docs`
}

export async function fetchOpenApiJson() {
  const url = getOpenApiUrl()
  const res = await fetch(url, { credentials: 'include' })
  if (!res.ok) throw new Error(`OpenAPI request failed: ${res.status}`)
  return res.json()
}
