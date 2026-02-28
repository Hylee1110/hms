import request, { setToken, setCurrentUserId } from './request'

export function register(data) {
  return request.post('/auth/register', data)
}

export function login(data) {
  return request.post('/auth/login', data).then((res) => {
    if (res?.data?.access_token) {
      setToken(res.data.access_token)
      if (res.data.user?.user_id != null) {
        setCurrentUserId(res.data.user.user_id)
      }
    }
    return res
  })
}

export function logout() {
  return request.post('/auth/logout').finally(() => {
    setToken(null)
    setCurrentUserId(null)
  })
}
