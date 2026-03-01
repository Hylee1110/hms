<template>
  <div class="page">
    <div class="card form-card">
      <h1>Change Password</h1>

      <div v-if="readOnly" class="warn-box">
        Current account is read-only. Password change is disabled.
      </div>

      <form @submit.prevent="onSubmit">
        <div class="field">
          <label>Old Password</label>
          <input v-model="form.old_password" type="password" required :disabled="readOnly" />
        </div>
        <div class="field">
          <label>New Password</label>
          <input v-model="form.new_password" type="password" required :disabled="readOnly" />
        </div>
        <p v-if="error" class="error-msg">{{ error }}</p>
        <button type="submit" class="btn primary" :disabled="loading || readOnly">Confirm</button>
      </form>

      <p class="link">
        <router-link to="/profile">Back to Profile</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { changePassword } from '../api/user'
import { getCurrentUserStatus } from '../api/request'

const router = useRouter()
const loading = ref(false)
const error = ref('')
const form = reactive({ old_password: '', new_password: '' })

const readOnly = computed(() => {
  const s = getCurrentUserStatus()
  return s != null && s !== 0
})

async function onSubmit() {
  error.value = ''
  if (readOnly.value) {
    error.value = 'Current account status does not allow modification'
    return
  }
  if (form.old_password === form.new_password) {
    error.value = 'New password must be different'
    return
  }
  loading.value = true
  try {
    await changePassword(form)
    router.push({ name: 'Profile' })
  } catch (e) {
    error.value = e.message || 'Change failed'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page { padding: 2rem; display: flex; justify-content: center; align-items: flex-start; min-height: 60vh; }
.form-card { width: 100%; max-width: 400px; }
.form-card h1 { margin-bottom: 1.5rem; font-size: 1.5rem; }
.warn-box { margin-bottom: 1rem; padding: .6rem .8rem; border: 1px solid rgba(245,158,11,.5); background: rgba(245,158,11,.1); color: #fcd34d; border-radius: 8px; }
.field { margin-bottom: 1rem; }
.field label { display: block; margin-bottom: .25rem; color: #94a3b8; font-size: .9rem; }
.field input { width: 100%; padding: .6rem; border: 1px solid rgba(255,255,255,.2); border-radius: 8px; background: rgba(0,0,0,.2); color: #e2e8f0; }
.error-msg { color: #f87171; font-size: .9rem; margin-bottom: .5rem; }
.btn { width: 100%; padding: .75rem; border: none; border-radius: 8px; font-size: 1rem; cursor: pointer; }
.btn.primary { background: #3b82f6; color: #fff; }
.btn:disabled { opacity: .6; cursor: not-allowed; }
.link { margin-top: 1rem; text-align: center; }
.link a { color: #60a5fa; }
</style>