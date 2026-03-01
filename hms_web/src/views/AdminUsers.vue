<template>
  <div class="page">
    <div class="card">
      <h1>User Management</h1>

      <form class="search" @submit.prevent="onSearch">
        <input v-model="keyword" type="text" placeholder="Search by username or real name" />
        <button type="submit" class="btn primary" :disabled="loading">Search</button>
        <button type="button" class="btn" :disabled="loading" @click="onReset">Reset</button>
      </form>

      <p v-if="error" class="error-msg">{{ error }}</p>
      <p v-if="loading" class="hint">Loading...</p>

      <div v-else class="table-wrap">
        <table class="table" v-if="users.length">
          <thead>
            <tr>
              <th>ID</th>
              <th>Username</th>
              <th>Real Name</th>
              <th>ID Card</th>
              <th>Age</th>
              <th>Gender</th>
              <th>Status</th>
              <th>Registered</th>
              <th>Updated</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="u in users" :key="u.user_id">
              <td>{{ u.user_id }}</td>
              <td>{{ u.username }}</td>
              <td>{{ u.real_name || '-' }}</td>
              <td>{{ u.id_card || '-' }}</td>
              <td>{{ u.age ?? '-' }}</td>
              <td>{{ genderText(u) }}</td>
              <td>{{ statusText(u) }}</td>
              <td>{{ formatTime(u.register_time) }}</td>
              <td>{{ formatTime(u.update_time) }}</td>
              <td class="actions">
                <button class="btn tiny" :disabled="savingUserId === u.user_id || u.status === 0" @click="setStatus(u, 0)">Normal</button>
                <button class="btn tiny warn" :disabled="savingUserId === u.user_id || u.status === 1" @click="setStatus(u, 1)">Abnormal</button>
                <button class="btn tiny danger" :disabled="savingUserId === u.user_id || u.status === 2" @click="setStatus(u, 2)">Disabled</button>
              </td>
            </tr>
          </tbody>
        </table>

        <p v-else class="hint">No users found</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { adminListUsers, adminUpdateUserStatus } from '../api/user'

const users = ref([])
const keyword = ref('')
const loading = ref(false)
const savingUserId = ref(null)
const error = ref('')

function toNum(v) {
  const n = Number(v)
  return Number.isFinite(n) ? n : null
}

function formatTime(t) {
  if (!t) return '-'
  return new Date(t).toLocaleString('zh-CN')
}

function genderText(u) {
  if (u.gender_text) return u.gender_text
  if (u.gender === 1) return 'Male'
  if (u.gender === 0) return 'Female'
  return '-'
}

function statusText(u) {
  if (u.status_text) return u.status_text
  if (u.status === 0) return 'Normal'
  if (u.status === 1) return 'Abnormal'
  if (u.status === 2) return 'Disabled'
  return '-'
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const res = await adminListUsers(keyword.value?.trim() || undefined)
    users.value = (res.data || []).map((u) => ({
      ...u,
      role: toNum(u.role),
      status: toNum(u.status),
      age: toNum(u.age),
      gender: toNum(u.gender),
    }))
  } catch (e) {
    error.value = e.message || 'Failed to load users'
  } finally {
    loading.value = false
  }
}

async function setStatus(user, status) {
  error.value = ''
  savingUserId.value = user.user_id
  try {
    await adminUpdateUserStatus(user.user_id, status)
    await load()
  } catch (e) {
    error.value = e.message || 'Failed to update status'
  } finally {
    savingUserId.value = null
  }
}

async function onSearch() {
  await load()
}

async function onReset() {
  keyword.value = ''
  await load()
}

onMounted(load)
</script>

<style scoped>
.page { padding: 2rem; }
.card h1 { margin-bottom: 1rem; font-size: 1.25rem; }
.search { display: flex; gap: 0.5rem; margin-bottom: 1rem; }
.search input { flex: 1; padding: 0.5rem; border: 1px solid rgba(255,255,255,.2); border-radius: 6px; background: rgba(0,0,0,.2); color: #e2e8f0; }
.error-msg { color: #f87171; margin-bottom: 0.5rem; }
.hint { color: #94a3b8; }
.table-wrap { overflow-x: auto; }
.table { width: 100%; border-collapse: collapse; }
.table th, .table td { padding: 0.5rem; border-bottom: 1px solid rgba(255,255,255,.08); white-space: nowrap; text-align: left; }
.actions { display: flex; gap: 0.25rem; }
.btn { padding: 0.45rem 0.8rem; border: 1px solid rgba(255,255,255,.2); border-radius: 6px; background: rgba(255,255,255,.08); color: #e2e8f0; cursor: pointer; }
.btn.primary { background: #3b82f6; border-color: #3b82f6; color: #fff; }
.btn.tiny { padding: 0.25rem 0.5rem; font-size: 0.85rem; }
.btn.warn { border-color: #f59e0b; color: #fcd34d; }
.btn.danger { border-color: #ef4444; color: #fecaca; }
.btn:disabled { opacity: .6; cursor: not-allowed; }
</style>
