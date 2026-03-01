import request, { setToken, setCurrentUserInfo } from './request'

export function register(data) {
  return request.post('/auth/register', data)
}

export function login(data) {
  return request.post('/auth/login', data).then((res) => {
    if (res?.data?.access_token) {
      setToken(res.data.access_token)
      const loginUser = res.data.user || null
      setCurrentUserInfo(loginUser)
      return request.get('/users/profile')
        .then((profileRes) => {
          const p = profileRes?.data || {}
          setCurrentUserInfo({
            user_id: p.user_id,
            username: p.username,
            role: p.role,
            role_text: p.role_text,
            status: p.status,
            status_text: p.status_text,
          })
          return {
            ...res,
            data: {
              ...res.data,
              user: {
                user_id: p.user_id,
                username: p.username,
                role: p.role,
                role_text: p.role_text,
                status: p.status,
                status_text: p.status_text,
              },
            },
          }
        })
        .catch(() => res)
    }
    return res
  })
}

export function logout() {
  return request.post('/auth/logout').finally(() => {
    setToken(null)
    setCurrentUserInfo(null)
  })
}
