import axios from 'axios'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' },
})

const TOKEN_KEY = 'hms_token'
const USER_ID_KEY = 'hms_user_id'
const USER_INFO_KEY = 'hms_user_info'

function toNullableNumber(v) {
  if (v == null || v === '') return null
  const n = Number(v)
  return Number.isFinite(n) ? n : null
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  if (token) localStorage.setItem(TOKEN_KEY, token)
  else localStorage.removeItem(TOKEN_KEY)
}

export function setCurrentUserId(userId) {
  if (userId != null) localStorage.setItem(USER_ID_KEY, String(userId))
  else localStorage.removeItem(USER_ID_KEY)
}

export function getCurrentUserId() {
  const v = localStorage.getItem(USER_ID_KEY)
  return v ? Number(v) : null
}

export function setCurrentUserInfo(user) {
  if (user) {
    const normalized = {
      ...user,
      user_id: toNullableNumber(user.user_id),
      role: toNullableNumber(user.role),
      status: toNullableNumber(user.status),
    }
    localStorage.setItem(USER_INFO_KEY, JSON.stringify(normalized))
    if (normalized.user_id != null) {
      setCurrentUserId(normalized.user_id)
    }
  } else {
    localStorage.removeItem(USER_INFO_KEY)
    setCurrentUserId(null)
  }
}

export function getCurrentUserInfo() {
  const raw = localStorage.getItem(USER_INFO_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch (_e) {
    return null
  }
}

export function getCurrentUserRole() {
  const user = getCurrentUserInfo()
  return toNullableNumber(user?.role)
}

export function getCurrentUserStatus() {
  const user = getCurrentUserInfo()
  return toNullableNumber(user?.status)
}

request.interceptors.request.use((config) => {
  const token = getToken()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use(
  (res) => res.data,
  (err) => {
    if (err.response?.status === 401) {
      setToken(null)
      setCurrentUserInfo(null)
      router.push({ name: 'Login' })
    }
    const data = err.response?.data
    const msg = data?.message || err.message || '请求失败'
    return Promise.reject(new Error(msg))
  }
)

export default request
