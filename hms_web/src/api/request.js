import axios from 'axios'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' },
})

const TOKEN_KEY = 'hms_token'
const USER_ID_KEY = 'hms_user_id'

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
      router.push({ name: 'Login' })
    }
    const data = err.response?.data
    const msg = data?.message || err.message || '请求失败'
    return Promise.reject(new Error(msg))
  }
)

export default request
