<template>
  <div class="page">
    <div class="card">
      <h1>Profile</h1>

      <template v-if="loading && !profile">Loading...</template>
      <template v-else-if="profile">
        <div v-if="!canModify" class="warn-box">
          Account is read-only. You can view data but cannot modify it.
        </div>

        <div class="profile-grid">
          <div class="row"><span class="label">User ID</span><span>{{ profile.user_id }}</span></div>
          <div class="row"><span class="label">Username</span><span>{{ profile.username }}</span></div>
          <div class="row"><span class="label">Account Level</span><span>{{ displayRoleText }}</span></div>
          <div class="row"><span class="label">Account Status</span><span>{{ displayStatusText }}</span></div>
          <div class="row"><span class="label">Real Name</span><span>{{ profile.real_name || '-' }}</span></div>
          <div class="row"><span class="label">ID Card</span><span>{{ profile.id_card || '-' }}</span></div>
          <div class="row"><span class="label">Age</span><span>{{ profile.age ?? '-' }}</span></div>
          <div class="row"><span class="label">Gender</span><span>{{ profile.gender_text ?? '-' }}</span></div>
          <div class="row"><span class="label">Registered</span><span>{{ formatTime(profile.register_time) }}</span></div>
          <div class="row"><span class="label">Updated</span><span>{{ formatTime(profile.update_time) }}</span></div>
        </div>

        <div class="actions" v-if="canModify">
          <button v-if="!editing" class="btn primary" @click="editing = true">Edit</button>
          <template v-else>
            <form @submit.prevent="onUpdate" class="edit-form">
              <div class="field">
                <label>Real Name</label>
                <input v-model="editForm.real_name" type="text" placeholder="2-50 chars" />
              </div>
              <div class="field">
                <label>ID Card</label>
                <input v-model="editForm.id_card" type="text" placeholder="18 chars" maxlength="18" />
              </div>
              <p v-if="error" class="error-msg">{{ error }}</p>
              <div class="btn-row">
                <button type="submit" class="btn primary" :disabled="saving">Save</button>
                <button type="button" class="btn" @click="cancelEdit">Cancel</button>
              </div>
            </form>
          </template>
        </div>
      </template>

      <p class="links">
        <router-link v-if="canModify" to="/password">Change Password</router-link>
        <a href="#" @click.prevent="onLogout">Logout</a>
      </p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { logout } from '../api/auth'
import { getProfile, updateProfile } from '../api/user'
import { setCurrentUserInfo } from '../api/request'

const router = useRouter()
const loading = ref(true)
const profile = ref(null)
const error = ref('')
const editing = ref(false)
const saving = ref(false)
const editForm = reactive({ real_name: '', id_card: '' })

const canModify = computed(() => {
  const s = profile.value?.status
  if (s == null || Number.isNaN(s)) return true
  return s === 0
})

const displayRoleText = computed(() => {
  if (profile.value?.role_text) return profile.value.role_text
  if (profile.value?.role === 1) return 'Admin'
  if (profile.value?.role === 0) return 'User'
  return '-'
})

const displayStatusText = computed(() => {
  if (profile.value?.status_text) return profile.value.status_text
  if (profile.value?.status === 0) return 'Normal'
  if (profile.value?.status === 1) return 'Abnormal'
  if (profile.value?.status === 2) return 'Disabled'
  return '-'
})

function formatTime(t) {
  if (!t) return '-'
  return new Date(t).toLocaleString('zh-CN')
}

function normalize(p) {
  return {
    ...p,
    role: Number.isFinite(Number(p?.role)) ? Number(p.role) : null,
    status: Number.isFinite(Number(p?.status)) ? Number(p.status) : null,
  }
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const res = await getProfile()
    profile.value = normalize(res.data || {})
    editForm.real_name = profile.value?.real_name || ''
    setCurrentUserInfo({
      user_id: profile.value?.user_id,
      username: profile.value?.username,
      role: profile.value?.role,
      role_text: profile.value?.role_text,
      status: profile.value?.status,
      status_text: profile.value?.status_text,
    })
  } catch (e) {
    error.value = e.message || 'Failed to load profile'
  } finally {
    loading.value = false
  }
}

function cancelEdit() {
  editing.value = false
  if (profile.value) {
    editForm.real_name = profile.value.real_name || ''
    editForm.id_card = ''
  }
}

async function onUpdate() {
  error.value = ''
  if (!canModify.value) {
    error.value = 'Current account status does not allow modification'
    return
  }
  if (!editForm.real_name?.trim() && !editForm.id_card?.trim()) {
    error.value = 'At least one field is required'
    return
  }
  saving.value = true
  try {
    const res = await updateProfile({
      real_name: editForm.real_name?.trim() || undefined,
      id_card: editForm.id_card?.trim() || undefined,
    })
    profile.value = normalize(res.data || {})
    editing.value = false
  } catch (e) {
    error.value = e.message || 'Update failed'
  } finally {
    saving.value = false
  }
}

async function onLogout() {
  await logout()
  router.push({ name: 'Login' })
}

onMounted(load)
</script>

<style scoped>
.page { padding: 2rem; max-width: 760px; margin: 0 auto; }
.card h1 { margin-bottom: 1rem; font-size: 1.25rem; }
.warn-box { margin-bottom: 1rem; padding: 0.6rem 0.8rem; border: 1px solid rgba(245,158,11,.5); background: rgba(245,158,11,.1); color: #fcd34d; border-radius: 8px; }
.profile-grid { margin-bottom: 1.5rem; }
.row { display: flex; padding: 0.4rem 0; border-bottom: 1px solid rgba(255,255,255,.06); }
.row .label { width: 120px; color: #94a3b8; }
.edit-form .field { margin-bottom: 0.75rem; }
.edit-form .field label { display: block; margin-bottom: 0.25rem; color: #94a3b8; font-size: 0.9rem; }
.edit-form .field input { width: 100%; padding: 0.5rem; border: 1px solid rgba(255,255,255,.2); border-radius: 6px; background: rgba(0,0,0,.2); color: #e2e8f0; }
.error-msg { color: #f87171; font-size: 0.9rem; margin-bottom: 0.5rem; }
.btn-row { display: flex; gap: 0.5rem; margin-top: 0.5rem; }
.btn { padding: 0.5rem 1rem; border: 1px solid rgba(255,255,255,.2); border-radius: 6px; background: rgba(255,255,255,.1); color: #e2e8f0; cursor: pointer; }
.btn.primary { background: #3b82f6; border-color: #3b82f6; color: #fff; }
.btn:disabled { opacity: .6; cursor: not-allowed; }
.actions { margin-bottom: 1rem; }
.links { margin-top: 1rem; display: flex; gap: 1rem; }
.links a { color: #60a5fa; }
</style>
