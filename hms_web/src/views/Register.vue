<template>
  <div class="page">
    <div class="card form-card">
      <h1>注册</h1>
      <form @submit.prevent="onSubmit">
        <div class="field">
          <label>用户名 <span class="req">*</span></label>
          <input v-model="form.username" type="text" placeholder="4-32位字母数字下划线" required />
        </div>
        <div class="field">
          <label>密码 <span class="req">*</span></label>
          <input v-model="form.password" type="password" placeholder="6-20位" required />
        </div>
        <div class="field">
          <label>真实姓名</label>
          <input v-model="form.real_name" type="text" placeholder="2-50位" />
        </div>
        <div class="field">
          <label>身份证号</label>
          <input v-model="form.id_card" type="text" placeholder="18位" maxlength="18" />
        </div>
        <p v-if="error" class="error-msg">{{ error }}</p>
        <button type="submit" class="btn primary" :disabled="loading">注册</button>
      </form>
      <p class="link">
        <router-link to="/login">已有账号？去登录</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/auth'

const router = useRouter()
const loading = ref(false)
const error = ref('')
const form = reactive({ username: '', password: '', real_name: '', id_card: '' })

async function onSubmit() {
  error.value = ''
  loading.value = true
  try {
    const payload = {
      username: form.username.trim(),
      password: form.password,
      real_name: form.real_name?.trim() || undefined,
      id_card: form.id_card?.trim() || undefined,
    }
    await register(payload)
    router.push({ name: 'Login' })
  } catch (e) {
    error.value = e.message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page { padding: 2rem; display: flex; justify-content: center; align-items: flex-start; min-height: 60vh; }
.form-card { width: 100%; max-width: 400px; }
.form-card h1 { margin-bottom: 1.5rem; font-size: 1.5rem; }
.req { color: #f87171; }
.field { margin-bottom: 1rem; }
.field label { display: block; margin-bottom: 0.25rem; color: #94a3b8; font-size: 0.9rem; }
.field input { width: 100%; padding: 0.6rem; border: 1px solid rgba(255,255,255,0.2); border-radius: 8px; background: rgba(0,0,0,0.2); color: #e2e8f0; }
.error-msg { color: #f87171; font-size: 0.9rem; margin-bottom: 0.5rem; }
.btn { width: 100%; padding: 0.75rem; border: none; border-radius: 8px; font-size: 1rem; cursor: pointer; }
.btn.primary { background: #10b981; color: #fff; }
.btn:disabled { opacity: 0.6; cursor: not-allowed; }
.link { margin-top: 1rem; text-align: center; }
.link a { color: #60a5fa; }
</style>
