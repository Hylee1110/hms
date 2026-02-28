<template>
  <div class="page">
    <div class="card form-card">
      <h1>登录</h1>
      <form @submit.prevent="onSubmit">
        <div class="field">
          <label>用户名</label>
          <input v-model="form.username" type="text" placeholder="4-32位字母数字下划线" required />
        </div>
        <div class="field">
          <label>密码</label>
          <input v-model="form.password" type="password" placeholder="6-20位" required />
        </div>
        <p v-if="error" class="error-msg">{{ error }}</p>
        <button type="submit" class="btn primary" :disabled="loading">登录</button>
      </form>
      <p class="link">
        <router-link to="/register">没有账号？去注册</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { login } from '../api/auth'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const error = ref('')
const form = reactive({ username: '', password: '' })

async function onSubmit() {
  error.value = ''
  loading.value = true
  try {
    await login(form)
    const redirect = route.query.redirect || '/body-metrics'
    router.push(redirect)
  } catch (e) {
    error.value = e.message || '登录失败'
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
