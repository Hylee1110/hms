import { createRouter, createWebHistory } from 'vue-router'
import { getToken, getCurrentUserRole } from '../api/request'

const routes = [
  { path: '/', redirect: { name: 'BodyMetrics' } },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { guest: true } },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue'), meta: { guest: true } },
  { path: '/body-metrics', name: 'BodyMetrics', component: () => import('../views/BodyMetrics.vue'), meta: { auth: true } },
  { path: '/heart-stream', name: 'HeartRateStream', component: () => import('../views/HeartRateStream.vue'), meta: { auth: true } },
  { path: '/health-daily', name: 'HealthDaily', component: () => import('../views/HealthDaily.vue'), meta: { auth: true } },
  { path: '/profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { auth: true } },
  { path: '/password', name: 'ChangePassword', component: () => import('../views/ChangePassword.vue'), meta: { auth: true } },
  { path: '/admin/users', name: 'AdminUsers', component: () => import('../views/AdminUsers.vue'), meta: { auth: true, admin: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, _from, next) => {
  const token = getToken()
  const role = getCurrentUserRole()
  const isAdmin = role === 1

  if (to.meta.auth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }

  if (to.meta.guest && token && (to.name === 'Login' || to.name === 'Register')) {
    next(isAdmin ? { name: 'AdminUsers' } : { name: 'BodyMetrics' })
    return
  }

  // If role is unknown (null), do not block admin route here.
  // Backend API still enforces admin permission.
  if (to.meta.admin && role != null && !isAdmin) {
    next({ name: 'BodyMetrics' })
    return
  }

  if (token && isAdmin && to.meta.auth && !to.meta.admin) {
    next({ name: 'AdminUsers' })
    return
  }

  next()
})

export default router
