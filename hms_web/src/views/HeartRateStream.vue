<template>
  <div class="page">
    <div class="card">
      <h1>Heart Rate Stream</h1>

      <section v-if="loading" class="section">Loading...</section>

      <section v-else class="section">
        <div class="headline">
          <div class="heart-rate">{{ heartRateText }}</div>
          <div class="status" :class="{ ok: sseConnected }">{{ statusText }}</div>
        </div>

        <div class="metrics">
          <div class="row"><span class="label">Steps</span><span>{{ stepsText }}</span></div>
          <div class="row"><span class="label">Calories</span><span>{{ caloriesText }}</span></div>
          <div class="row"><span class="label">Distance</span><span>{{ distanceText }}</span></div>
          <div class="row"><span class="label">Stress</span><span>{{ stressText }}</span></div>
          <div class="row"><span class="label">Resting HR</span><span>{{ restingHeartRateText }}</span></div>
          <div class="row"><span class="label">Body Battery</span><span>{{ bodyBatteryText }}</span></div>
          <div class="row"><span class="label">Sleep Total</span><span>{{ sleepDurationText }}</span></div>
          <div class="row"><span class="label">Device</span><span>{{ deviceText }}</span></div>
          <div class="row"><span class="label">Timestamp</span><span>{{ timestampText }}</span></div>
          <div class="row"><span class="label">Received At</span><span>{{ receivedAtText }}</span></div>
          <div class="row"><span class="label">Updates</span><span>{{ updateCount }}</span></div>
          <div class="row"><span class="label">Source</span><span>{{ sourceText }}</span></div>
          <div class="row"><span class="label">Seq</span><span>{{ seqText }}</span></div>
          <div class="row"><span class="label">Ingested</span><span>{{ ingestedText }}</span></div>
        </div>

        <p v-if="error" class="error-msg">{{ error }}</p>

        <div class="btn-row">
          <button type="button" class="btn primary" :disabled="loading" @click="reloadNow">
            Refresh
          </button>
        </div>

        <pre class="raw">Raw Query: {{ rawPayloadText }}</pre>
        <div class="debug">Debug: {{ debugText }}</div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import {
  createHeartStreamEventSource,
  getHeartStreamActiveBaseUrl,
  getHeartStreamBaseUrlCandidates,
  getHeartStreamDebugState,
  getLatestHeartStreamData,
  setHeartStreamActiveBaseUrl,
} from '../api/heartRateStream'

const loading = ref(true)
const error = ref('')
const statusText = ref('Connecting...')
const sseConnected = ref(false)
const updateCount = ref(0)
const debugText = ref('--')
const data = ref({
  heartRate: 0,
  restingHeartRate: null,
  stressLevel: null,
  bodyBattery: null,
  sleepDuration: null,
  steps: 0,
  calories: 0,
  distanceCm: 0,
  device: 'Unknown Device',
  timestamp: 0,
  receivedAt: 0,
  rawQuery: {},
})
const lastReceivedAt = ref(0)

let eventSource = null
let latestTimer = null
let debugTimer = null

function asSafeNumber(value) {
  const n = Number(value)
  return Number.isFinite(n) ? n : 0
}

function formatDateMs(ms) {
  if (!ms) return '--'
  return new Date(ms).toLocaleString('zh-CN')
}

function formatUnixSeconds(sec) {
  if (!sec) return '--'
  return `${sec} (${new Date(sec * 1000).toLocaleString('zh-CN')})`
}

function formatDistanceKm(distanceCm) {
  if (!Number.isFinite(distanceCm) || distanceCm < 0) return '--'
  return `${(distanceCm / 100000).toFixed(2)} km`
}

function normalizePayload(payload) {
  const incoming = payload || {}
  return {
    heartRate: Math.floor(asSafeNumber(incoming.heartRate)),
    restingHeartRate: incoming.restingHeartRate == null ? null : Math.floor(asSafeNumber(incoming.restingHeartRate)),
    stressLevel: incoming.stressLevel == null ? null : Math.floor(asSafeNumber(incoming.stressLevel)),
    bodyBattery: incoming.bodyBattery == null ? null : Math.floor(asSafeNumber(incoming.bodyBattery)),
    sleepDuration: incoming.sleepDuration == null ? null : Math.floor(asSafeNumber(incoming.sleepDuration)),
    steps: Math.floor(asSafeNumber(incoming.steps)),
    calories: Math.floor(asSafeNumber(incoming.calories)),
    distanceCm: Math.floor(asSafeNumber(incoming.distanceCm)),
    device: incoming.device || 'Unknown Device',
    timestamp: Math.floor(asSafeNumber(incoming.timestamp)),
    receivedAt: Math.floor(asSafeNumber(incoming.receivedAt)),
    rawQuery: incoming.rawQuery || {},
  }
}

function applyPayload(payload, onlyNew = true) {
  const next = normalizePayload(payload)
  if (onlyNew && next.receivedAt > 0 && next.receivedAt <= lastReceivedAt.value) {
    return
  }
  if (next.receivedAt > 0) {
    lastReceivedAt.value = next.receivedAt
    updateCount.value += 1
  }
  data.value = next
}

async function loadLatest(onlyNew = true) {
  const latest = await getLatestHeartStreamData()
  applyPayload(latest, onlyNew)
}

async function loadDebug() {
  try {
    const debug = await getHeartStreamDebugState()
    debugText.value = `base=${getHeartStreamActiveBaseUrl()}, ingest=${debug.ingestCount || 0}, sseClients=${debug.sseClientCount || 0}, lastPath=${debug.lastRequestPath || '--'}`
  } catch (_) {
    debugText.value = 'Unavailable'
  }
}

function connectEvents() {
  const candidates = getHeartStreamBaseUrlCandidates()
  let candidateIndex = 0

  const bindSse = () => {
    const baseUrl = candidates[candidateIndex]
    if (!baseUrl) {
      statusText.value = 'SSE failed, polling only'
      sseConnected.value = false
      return
    }

    setHeartStreamActiveBaseUrl(baseUrl)
    statusText.value = `Connecting... (${baseUrl})`
    eventSource = createHeartStreamEventSource()
    let opened = false

    eventSource.onopen = () => {
      opened = true
      statusText.value = 'Connected (SSE)'
      sseConnected.value = true
    }

    eventSource.onmessage = (event) => {
      try {
        const payload = JSON.parse(event.data)
        applyPayload(payload, true)
      } catch (_) {
        // Ignore invalid event payload.
      }
    }

    eventSource.addEventListener('heart-rate', (event) => {
      try {
        const payload = JSON.parse(event.data)
        applyPayload(payload, true)
      } catch (_) {
        // Ignore invalid event payload.
      }
    })

    eventSource.onerror = () => {
      sseConnected.value = false
      if (!opened && candidateIndex < candidates.length - 1) {
        eventSource.close()
        eventSource = null
        candidateIndex += 1
        bindSse()
        return
      }
      statusText.value = 'SSE unstable, polling fallback'
    }
  }

  bindSse()
}

function startPolling() {
  if (latestTimer == null) {
    latestTimer = setInterval(() => {
      loadLatest(true).catch(() => {})
    }, 1000)
  }
  if (debugTimer == null) {
    debugTimer = setInterval(() => {
      loadDebug().catch(() => {})
    }, 2000)
  }
}

async function reloadNow() {
  error.value = ''
  try {
    await loadLatest(false)
    await loadDebug()
  } catch (e) {
    error.value = e.message || 'Refresh failed'
  }
}

const heartRateText = computed(() => (data.value.heartRate > 0 ? String(data.value.heartRate) : '--'))
const stepsText = computed(() => String(data.value.steps || 0))
const caloriesText = computed(() => `${data.value.calories || 0} kcal`)
const distanceText = computed(() => formatDistanceKm(data.value.distanceCm))
const stressText = computed(() => (data.value.stressLevel == null ? '--' : String(data.value.stressLevel)))
const restingHeartRateText = computed(() => (data.value.restingHeartRate == null ? '--' : `${data.value.restingHeartRate} bpm`))
const bodyBatteryText = computed(() => (data.value.bodyBattery == null ? '--' : String(data.value.bodyBattery)))
const sleepDurationText = computed(() => (data.value.sleepDuration == null ? '--' : `${data.value.sleepDuration} min`))
const deviceText = computed(() => data.value.device || '--')
const timestampText = computed(() => formatUnixSeconds(data.value.timestamp))
const receivedAtText = computed(() => formatDateMs(data.value.receivedAt))
const sourceText = computed(() => data.value.rawQuery.source || '--')
const seqText = computed(() => data.value.rawQuery.seq || '--')
const ingestedText = computed(() => (data.value.receivedAt > 0 ? 'Yes' : 'No'))
const rawPayloadText = computed(() => JSON.stringify(data.value.rawQuery || {}, null, 2))

onMounted(async () => {
  loading.value = true
  error.value = ''

  try {
    await loadLatest(false)
    await loadDebug()
  } catch (e) {
    error.value = e.message || 'Load failed'
    statusText.value = 'Connect failed'
  } finally {
    loading.value = false
  }

  connectEvents()
  startPolling()
})

onBeforeUnmount(() => {
  if (eventSource) {
    eventSource.close()
    eventSource = null
  }
  if (latestTimer) {
    clearInterval(latestTimer)
    latestTimer = null
  }
  if (debugTimer) {
    clearInterval(debugTimer)
    debugTimer = null
  }
})
</script>

<style scoped>
.page {
  padding: 2rem;
  max-width: 720px;
  margin: 0 auto;
}
.card h1 {
  margin-bottom: 1rem;
  font-size: 1.25rem;
}
.section {
  margin-top: 1rem;
}
.headline {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 1rem;
  gap: 1rem;
}
.heart-rate {
  color: #ef4444;
  font-size: 3.5rem;
  line-height: 1;
  font-weight: 800;
}
.status {
  color: #facc15;
  font-size: 0.9rem;
}
.status.ok {
  color: #22c55e;
}
.metrics {
  margin-bottom: 1rem;
}
.row {
  display: flex;
  padding: 0.4rem 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}
.row .label {
  width: 140px;
  color: #94a3b8;
}
.error-msg {
  color: #f87171;
  font-size: 0.9rem;
  margin-bottom: 0.5rem;
}
.btn-row {
  display: flex;
  gap: 0.5rem;
  margin-top: 0.5rem;
}
.btn {
  padding: 0.5rem 1rem;
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.08);
  color: #e2e8f0;
  cursor: pointer;
}
.btn.primary {
  background: #3b82f6;
  border-color: #3b82f6;
  color: #fff;
}
.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.raw {
  margin-top: 1rem;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.25);
  padding: 0.65rem;
  color: #93c5fd;
  font-size: 0.8rem;
  white-space: pre-wrap;
  word-break: break-word;
}
.debug {
  margin-top: 0.5rem;
  color: #94a3b8;
  font-size: 0.8rem;
}
</style>
