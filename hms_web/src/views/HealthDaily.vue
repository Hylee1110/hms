<template>
  <div class="page">
    <div class="card">
      <h1>Daily Health</h1>

      <section v-if="loading" class="section">Loading...</section>

      <section v-else class="section">
        <div class="header-row">
          <h2>Yesterday</h2>
          <button type="button" class="btn primary" :disabled="loading" @click="load">Refresh</button>
        </div>

        <div v-if="yesterday" class="metrics">
          <div class="row"><span class="label">Date</span><span>{{ yesterday.recordDate || '--' }}</span></div>
          <div class="row"><span class="label">Avg HR</span><span>{{ formatNumber(yesterday.avgHeartRate) }}</span></div>
          <div class="row"><span class="label">Resting HR</span><span>{{ formatNumber(yesterday.restingHeartRate) }}</span></div>
          <div class="row"><span class="label">Max HR</span><span>{{ formatNumber(yesterday.maxHeartRate) }}</span></div>
          <div class="row"><span class="label">Stress</span><span>{{ formatNumber(yesterday.stressLevel) }}</span></div>
          <div class="row"><span class="label">Body Battery</span><span>{{ formatNumber(yesterday.bodyBattery) }}</span></div>
          <div class="row"><span class="label">Sleep Total</span><span>{{ formatMinutes(yesterday.sleepDuration) }}</span></div>
        </div>
        <p v-else class="empty">No daily data for yesterday.</p>

        <h2 class="mt">Recent {{ recentDays }} Days (Exclude Today)</h2>
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>Date</th>
                <th>Avg HR</th>
                <th>Resting</th>
                <th>Max</th>
                <th>Stress</th>
                <th>Battery</th>
                <th>Sleep</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in recentList" :key="item.id || item.recordDate">
                <td>{{ item.recordDate || '--' }}</td>
                <td>{{ formatNumber(item.avgHeartRate) }}</td>
                <td>{{ formatNumber(item.restingHeartRate) }}</td>
                <td>{{ formatNumber(item.maxHeartRate) }}</td>
                <td>{{ formatNumber(item.stressLevel) }}</td>
                <td>{{ formatNumber(item.bodyBattery) }}</td>
                <td>{{ formatMinutes(item.sleepDuration) }}</td>
              </tr>
              <tr v-if="!recentList.length">
                <td colspan="7" class="empty-cell">No records.</td>
              </tr>
            </tbody>
          </table>
        </div>

        <p v-if="error" class="error-msg">{{ error }}</p>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import {
  getCurrentUserRecentHealthDaily,
} from '../api/healthDaily'

const loading = ref(true)
const error = ref('')
const yesterday = ref(null)
const recentList = ref([])
const recentDays = ref(7)

function formatNumber(value) {
  return value == null ? '--' : String(value)
}

function formatMinutes(value) {
  if (value == null) return '--'
  const minutes = Number(value)
  if (!Number.isFinite(minutes) || minutes < 0) return '--'
  const hours = Math.floor(minutes / 60)
  const remain = minutes % 60
  return `${hours}h ${remain}m`
}

function localDateKey(date = new Date()) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const recentRes = await getCurrentUserRecentHealthDaily(recentDays.value + 1)
    const todayDateKey = localDateKey()
    const rows = (recentRes?.data || []).filter((item) => item?.recordDate !== todayDateKey)

    yesterday.value = rows.length ? rows[0] : null
    recentList.value = rows.slice(0, recentDays.value)
  } catch (e) {
    error.value = e.message || 'Load failed'
    yesterday.value = null
    recentList.value = []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page { padding: 2rem; max-width: 900px; margin: 0 auto; }
.card h1 { margin-bottom: 1rem; font-size: 1.25rem; }
.section { margin-top: 1rem; }
.header-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: .75rem; }
.metrics { margin-bottom: 1rem; }
.row { display: flex; padding: .35rem 0; border-bottom: 1px solid rgba(255,255,255,.06); }
.label { width: 140px; color: #94a3b8; }
.mt { margin-top: 1.25rem; margin-bottom: .5rem; font-size: 1rem; }
.table-wrap { overflow: auto; border: 1px solid rgba(255,255,255,.1); border-radius: 8px; }
.table { width: 100%; border-collapse: collapse; min-width: 640px; }
.table th, .table td { padding: .55rem .65rem; border-bottom: 1px solid rgba(255,255,255,.06); text-align: left; }
.table th { color: #cbd5e1; font-weight: 600; background: rgba(15,23,42,.65); }
.table td { color: #e2e8f0; }
.empty, .empty-cell { color: #94a3b8; }
.empty-cell { text-align: center; }
.error-msg { color: #f87171; margin-top: .75rem; }
.btn { padding: .4rem .85rem; border-radius: 6px; border: 1px solid rgba(255,255,255,.2); background: rgba(255,255,255,.08); color: #e2e8f0; cursor: pointer; }
.btn.primary { background: #3b82f6; border-color: #3b82f6; color: #fff; }
.btn:disabled { opacity: .6; cursor: not-allowed; }
</style>
