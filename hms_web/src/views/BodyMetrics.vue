<template>
  <div class="page">
    <div class="card">
      <h1>Body Metrics</h1>

      <div v-if="readOnly" class="warn-box">
        Current account is read-only. Modifications are disabled.
      </div>

      <section v-if="loading" class="section">Loading...</section>

      <section v-else class="section">
        <div class="metrics">
          <div class="row clickable" @click="focusHeight">
            <span class="label">Height (cm)</span>
            <input ref="heightInput" v-model.number="form.height" type="number" step="0.01" min="50" max="300" class="inline-input" :disabled="readOnly" />
          </div>
          <div class="row clickable" @click="focusWeight">
            <span class="label">Weight (kg)</span>
            <input ref="weightInput" v-model.number="form.weight" type="number" step="0.01" min="20" max="500" class="inline-input" :disabled="readOnly" />
          </div>
          <div class="row"><span class="label">BMI</span><span>{{ bmiText }}</span></div>
          <div class="row"><span class="label">BMI Status</span><span>{{ bmiCategory }}</span></div>
          <div class="row"><span class="label">Std Weight</span><span>{{ displayStandardWeight }}</span></div>
          <div class="row"><span class="label">Created</span><span>{{ displayCreatedAt }}</span></div>
          <div class="row"><span class="label">Updated</span><span>{{ displayUpdatedAt }}</span></div>
        </div>

        <p v-if="error" class="error-msg">{{ error }}</p>

        <div class="btn-row">
          <button type="button" class="btn primary" :disabled="saving || readOnly" @click="onSubmit">
            {{ metrics ? 'Save Changes' : 'Save' }}
          </button>
          <button v-if="metrics" type="button" class="btn danger" :disabled="saving || readOnly" @click="onDelete">Delete</button>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import {
  createCurrentUserBodyMetrics,
  deleteCurrentUserBodyMetrics,
  getCurrentUserBodyMetrics,
  updateCurrentUserBodyMetrics,
} from '../api/bodyMetrics'
import { getCurrentUserStatus } from '../api/request'

const loading = ref(true)
const saving = ref(false)
const error = ref('')
const metrics = ref(null)
const form = reactive({ height: null, weight: null })
const heightInput = ref(null)
const weightInput = ref(null)

const readOnly = computed(() => {
  const s = getCurrentUserStatus()
  return s != null && s !== 0
})

function formatTime(t) {
  if (!t) return '-'
  return new Date(t).toLocaleString('zh-CN')
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const res = await getCurrentUserBodyMetrics()
    metrics.value = res.data || null
    form.height = metrics.value?.height ?? null
    form.weight = metrics.value?.weight ?? null
  } catch (_e) {
    metrics.value = null
    form.height = null
    form.weight = null
  } finally {
    loading.value = false
  }
}

async function onSubmit() {
  error.value = ''
  if (readOnly.value) {
    error.value = 'Current account status does not allow modification'
    return
  }
  if (!form.height && !form.weight) {
    error.value = 'Please input at least one field'
    return
  }
  saving.value = true
  try {
    const payload = {}
    if (form.height != null) payload.height = form.height
    if (form.weight != null) payload.weight = form.weight
    const res = metrics.value
      ? await updateCurrentUserBodyMetrics(payload)
      : await createCurrentUserBodyMetrics(payload)
    metrics.value = res.data
  } catch (e) {
    error.value = e.message || 'Save failed'
  } finally {
    saving.value = false
  }
}

async function onDelete() {
  if (!metrics.value) return
  if (readOnly.value) {
    error.value = 'Current account status does not allow modification'
    return
  }
  if (!window.confirm('Delete this record?')) return
  saving.value = true
  try {
    await deleteCurrentUserBodyMetrics()
    metrics.value = null
    form.height = null
    form.weight = null
  } catch (e) {
    error.value = e.message || 'Delete failed'
  } finally {
    saving.value = false
  }
}

const bmiValue = computed(() => (metrics.value?.bmi != null ? Number(metrics.value.bmi) : null))
const bmiText = computed(() => (bmiValue.value != null ? bmiValue.value.toFixed(2) : ''))
const bmiCategory = computed(() => {
  const v = bmiValue.value
  if (v == null) return ''
  if (v < 18.5) return 'Underweight'
  if (v < 24) return 'Normal'
  if (v < 28) return 'Overweight'
  return 'Obese'
})
const displayStandardWeight = computed(() => (metrics.value?.standardWeight != null ? metrics.value.standardWeight.toFixed(2) : ''))
const displayCreatedAt = computed(() => (metrics.value ? formatTime(metrics.value.createdAt) : '-'))
const displayUpdatedAt = computed(() => (metrics.value ? formatTime(metrics.value.updatedAt) : '-'))

function focusHeight() {
  if (readOnly.value) return
  nextTick(() => heightInput.value?.focus())
}

function focusWeight() {
  if (readOnly.value) return
  nextTick(() => weightInput.value?.focus())
}

onMounted(load)
</script>

<style scoped>
.page { padding: 2rem; max-width: 720px; margin: 0 auto; }
.card h1 { margin-bottom: 1rem; font-size: 1.25rem; }
.warn-box { margin-bottom: 1rem; padding: .6rem .8rem; border: 1px solid rgba(245,158,11,.5); background: rgba(245,158,11,.1); color: #fcd34d; border-radius: 8px; }
.section { margin-top: 1rem; }
.metrics { margin-bottom: 1.5rem; }
.row { display: flex; padding: .4rem 0; border-bottom: 1px solid rgba(255,255,255,.06); }
.row.clickable { cursor: pointer; }
.row.clickable:hover { background: rgba(255,255,255,.04); }
.row .label { width: 140px; color: #94a3b8; }
.inline-input { flex: 1; max-width: 180px; padding: .25rem .5rem; border: 1px solid rgba(255,255,255,.2); border-radius: 4px; background: rgba(0,0,0,.2); color: #e2e8f0; text-align: right; }
.error-msg { color: #f87171; font-size: .9rem; margin-bottom: .5rem; }
.btn-row { display: flex; gap: .5rem; margin-top: .5rem; }
.btn { padding: .5rem 1rem; border-radius: 6px; border: 1px solid rgba(255,255,255,.2); background: rgba(255,255,255,.08); color: #e2e8f0; cursor: pointer; }
.btn.primary { background: #3b82f6; border-color: #3b82f6; color: #fff; }
.btn.danger { border-color: #f97373; color: #fecaca; }
.btn:disabled { opacity: .6; cursor: not-allowed; }
</style>