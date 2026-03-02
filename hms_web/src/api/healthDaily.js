import request from './request'
import { getCurrentUserId } from './request'

function requireCurrentUserId() {
  const userId = getCurrentUserId()
  if (!userId) {
    throw new Error('Not logged in')
  }
  return userId
}

export function getCurrentUserTodayHealthDaily() {
  const userId = requireCurrentUserId()
  return request.get(`/v1/users/${userId}/health-daily/today`)
}

export function getCurrentUserRecentHealthDaily(days = 7) {
  const userId = requireCurrentUserId()
  return request.get(`/v1/users/${userId}/health-daily/recent`, {
    params: { days },
  })
}
