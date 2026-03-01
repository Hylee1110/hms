import request from './request'

export function getProfile() {
  return request.get('/users/profile')
}

export function updateProfile(data) {
  return request.put('/users/profile', data)
}

export function changePassword(data) {
  return request.put('/users/password', data)
}

export function adminListUsers(keyword) {
  return request.get('/users/admin/list', { params: { keyword } })
}

export function adminUpdateUserStatus(userId, status) {
  return request.put(`/users/admin/${userId}/status`, { status })
}
