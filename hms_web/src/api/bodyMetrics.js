import request from './request'
import { getCurrentUserId } from './request'

export function getCurrentUserBodyMetrics() {
  const userId = getCurrentUserId()
  if (!userId) {
    return Promise.reject(new Error('未登录或用户信息缺失'))
  }
  return request.get(`/v1/users/${userId}/body-metrics`)
}

export function createCurrentUserBodyMetrics(data) {
  const userId = getCurrentUserId()
  if (!userId) {
    return Promise.reject(new Error('未登录或用户信息缺失'))
  }
  return request.post(`/v1/users/${userId}/body-metrics`, data)
}

export function updateCurrentUserBodyMetrics(data) {
  const userId = getCurrentUserId()
  if (!userId) {
    return Promise.reject(new Error('未登录或用户信息缺失'))
  }
  return request.put(`/v1/users/${userId}/body-metrics`, data)
}

export function deleteCurrentUserBodyMetrics() {
  const userId = getCurrentUserId()
  if (!userId) {
    return Promise.reject(new Error('未登录或用户信息缺失'))
  }
  return request.delete(`/v1/users/${userId}/body-metrics`)
}

