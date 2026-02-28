function normalizeBaseUrl(url) {
  const raw = (url || '').trim()
  if (!raw) return ''
  return raw.endsWith('/') ? raw.slice(0, -1) : raw
}

function unique(list) {
  return [...new Set(list.filter(Boolean))]
}

const ENV_BASE_URL = normalizeBaseUrl(import.meta.env.VITE_HEART_STREAM_BASE_URL || '')
const BASE_URL_CANDIDATES = unique([ENV_BASE_URL, '/api/stream', '/stream'])
let activeBaseUrl = BASE_URL_CANDIDATES[0] || '/api/stream'

function orderedBaseUrls() {
  return unique([activeBaseUrl, ...BASE_URL_CANDIDATES])
}

function buildUrl(baseUrl, path) {
  return `${baseUrl}${path}`
}

async function requestJson(path, defaultErrorMessage) {
  let lastError = null
  for (const baseUrl of orderedBaseUrls()) {
    try {
      const res = await fetch(buildUrl(baseUrl, path), { cache: 'no-store' })
      if (!res.ok) {
        throw new Error(`心率流请求失败: ${res.status}`)
      }
      const json = await res.json()
      if (!json?.ok) {
        throw new Error(json?.error || defaultErrorMessage)
      }
      activeBaseUrl = baseUrl
      return json
    } catch (e) {
      lastError = e
    }
  }
  throw lastError || new Error(defaultErrorMessage)
}

export async function getLatestHeartStreamData() {
  const json = await requestJson('/latest', '获取最新心率流数据失败')
  return json.data || {}
}

export async function getHeartStreamDebugState() {
  const json = await requestJson('/debug/state', '获取心率流调试信息失败')
  return json.debug || {}
}

export function getHeartStreamBaseUrlCandidates() {
  return orderedBaseUrls()
}

export function getHeartStreamActiveBaseUrl() {
  return activeBaseUrl
}

export function setHeartStreamActiveBaseUrl(baseUrl) {
  const normalized = normalizeBaseUrl(baseUrl)
  if (normalized) {
    activeBaseUrl = normalized
  }
}

export function createHeartStreamEventSource() {
  return new EventSource(buildUrl(activeBaseUrl, '/events'))
}
