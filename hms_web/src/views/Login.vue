<template>
  <div class="page">
    <div class="card form-card">
      <h1>Login</h1>
      <form @submit.prevent="onSubmit">
        <div class="field">
          <label>Username</label>
          <input v-model="form.username" type="text" placeholder="4-32 chars" required />
        </div>
        <div class="field">
          <label>Password</label>
          <input v-model="form.password" type="password" placeholder="6-20 chars" required />
        </div>
        <p v-if="error" class="error-msg">{{ error }}</p>
        <button type="submit" class="btn primary" :disabled="loading">Login</button>
      </form>
      <p class="link">
        <router-link to="/register">No account? Register</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { login } from '../api/auth'
import { getProfile } from '../api/user'
import { setCurrentUserInfo } from '../api/request'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const error = ref('')
const form = reactive({ username: '', password: '' })

function toNum(v) {
  const n = Number(v)
  return Number.isFinite(n) ? n : null
}

async function onSubmit() {
  error.value = ''
  loading.value = true
  try {
    const loginRes = await login(form)
    let user = loginRes?.data?.user || {}

    let role = toNum(user.role)
    let status = toNum(user.status)

    // Fallback: if login payload misses role/status, load profile once.
    if (role == null || status == null) {
      const profileRes = await getProfile()
      const p = profileRes?.data || {}
      user = {
        user_id: p.user_id,
        username: p.username,
        role: p.role,
        role_text: p.role_text,
        status: p.status,
        status_text: p.status_text,
      }
      setCurrentUserInfo(user)
      role = toNum(user.role)
      status = toNum(user.status)
    }

    if (status === 1) {
      window.alert('Account status is abnormal: read-only mode enabled.')
    }

    if (role === 1) {
      router.push({ name: 'AdminUsers' })
      return
    }

    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/body-metrics'
    router.push(redirect)
  } catch (e) {
    error.value = e.message || 'Login failed'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page { padding: 2rem; display: flex; justify-content: center; align-items: flex-start; min-height: 60vh; }
.form-card { width: 100%; max-width: 400px; }
.form-card h1 { margin-bottom: 1.5rem; font-size: 1.5rem; }
.field { margin-bottom: 1rem; }
.field label { display: block; margin-bottom: 0.25rem; color: #94a3b8; font-size: 0.9rem; }
.field input { width: 100%; padding: 0.6rem; border: 1px solid rgba(255,255,255,0.2); border-radius: 8px; background: rgba(0,0,0,0.2); color: #e2e8f0; }
.error-msg { color: #f87171; font-size: 0.9rem; margin-bottom: 0.5rem; }
.btn { width: 100%; padding: 0.75rem; border: none; border-radius: 8px; font-size: 1rem; cursor: pointer; }
.btn.primary { background: #3b82f6; color: #fff; }
.btn:disabled { opacity: 0.6; cursor: not-allowed; }
.link { margin-top: 1rem; text-align: center; }
.link a { color: #60a5fa; }
</style>