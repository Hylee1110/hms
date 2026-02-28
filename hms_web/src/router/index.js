import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../api/request'

const routes = [
  { path: '/', redirect: { name: 'BodyMetrics' } },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { guest: true } },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue'), meta: { guest: true } },
  { path: '/body-metrics', name: 'BodyMetrics', component: () => import('../views/BodyMetrics.vue'), meta: { auth: true } },
  { path: '/heart-stream', name: 'HeartRateStream', component: () => import('../views/HeartRateStream.vue'), meta: { auth: true } },
  { path: '/profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { auth: true } },
  { path: '/password', name: 'ChangePassword', component: () => import('../views/ChangePassword.vue'), meta: { auth: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, _from, next) => {
  const token = getToken()
  if (to.meta.auth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.guest && token && (to.name === 'Login' || to.name === 'Register')) {
    next({ name: 'BodyMetrics' })
  } else {
    next()
  }
})

export default router
