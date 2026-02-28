<template>
  <div class="page">
    <div class="card">
      <h1>身体基础指标</h1>

      <section v-if="loading" class="section">
        加载中...
      </section>

      <section v-else class="section">
        <div class="metrics">
          <div class="row clickable" @click="focusHeight">
            <span class="label">身高(cm)</span>
            <input
              ref="heightInput"
              v-model.number="form.height"
              type="number"
              step="0.01"
              min="50"
              max="300"
              class="inline-input"
              placeholder="点击输入"
            />
          </div>
          <div class="row clickable" @click="focusWeight">
            <span class="label">体重(kg)</span>
            <input
              ref="weightInput"
              v-model.number="form.weight"
              type="number"
              step="0.01"
              min="20"
              max="500"
              class="inline-input"
              placeholder="点击输入"
            />
          </div>
          <div class="row"><span class="label">BMI</span><span>{{ bmiText }}</span></div>
          <div class="row"><span class="label">体重状态</span><span>{{ bmiCategory }}</span></div>
          <div class="row"><span class="label">标准体重(kg)</span><span>{{ displayStandardWeight }}</span></div>
          <div class="row"><span class="label">创建时间</span><span>{{ displayCreatedAt }}</span></div>
          <div class="row"><span class="label">更新时间</span><span>{{ displayUpdatedAt }}</span></div>
        </div>
        <p v-if="error" class="error-msg">{{ error }}</p>
        <div class="btn-row">
          <button type="button" class="btn primary" :disabled="saving" @click="onSubmit">
            {{ metrics ? '保存修改' : '保存' }}
          </button>
          <button
            v-if="metrics"
            type="button"
            class="btn danger"
            @click="onDelete"
            :disabled="saving"
          >
            删除记录
          </button>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import {
  getCurrentUserBodyMetrics,
  createCurrentUserBodyMetrics,
  updateCurrentUserBodyMetrics,
  deleteCurrentUserBodyMetrics,
} from '../api/bodyMetrics'

const loading = ref(true)
const saving = ref(false)
const error = ref('')
const metrics = ref(null)
const form = reactive({ height: null, weight: null })
const heightInput = ref(null)
const weightInput = ref(null)

function formatTime(t) {
  if (!t) return '-'
  const d = new Date(t)
  return d.toLocaleString('zh-CN')
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const res = await getCurrentUserBodyMetrics()
    metrics.value = res.data || null
    if (metrics.value) {
      form.height = metrics.value.height
      form.weight = metrics.value.weight
    } else {
      form.height = null
      form.weight = null
    }
  } catch (e) {
    // 若后端返回“数据不存在”或 404，可在这里视为无数据
    metrics.value = null
    form.height = null
    form.weight = null
  } finally {
    loading.value = false
  }
}

async function onSubmit() {
  error.value = ''
  if (!form.height && !form.weight) {
    error.value = '请至少填写身高或体重'
    return
  }
  if (!form.height || !form.weight) {
    error.value = '新增/修改时建议同时填写身高和体重'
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
    error.value = e.message || '保存失败'
  } finally {
    saving.value = false
  }
}

async function onDelete() {
  if (!metrics.value) return
  if (!window.confirm('确定要删除该身体指标记录吗？')) return
  saving.value = true
  error.value = ''
  try {
    await deleteCurrentUserBodyMetrics()
    metrics.value = null
    form.height = null
    form.weight = null
  } catch (e) {
    error.value = e.message || '删除失败'
  } finally {
    saving.value = false
  }
}

const bmiValue = computed(() =>
  metrics.value && metrics.value.bmi != null ? Number(metrics.value.bmi) : null
)

const bmiText = computed(() => (bmiValue.value != null ? bmiValue.value.toFixed(2) : ''))

const bmiCategory = computed(() => {
  const v = bmiValue.value
  if (v == null) return ''
  if (v < 18.5) return '偏瘦'
  if (v < 24) return '正常'
  if (v < 28) return '超重'
  return '肥胖'
})

const displayStandardWeight = computed(() => {
  if (metrics.value && metrics.value.standardWeight != null) {
    return metrics.value.standardWeight.toFixed(2)
  }
  return ''
})

const displayCreatedAt = computed(() =>
  metrics.value ? formatTime(metrics.value.createdAt) : '-'
)

const displayUpdatedAt = computed(() =>
  metrics.value ? formatTime(metrics.value.updatedAt) : '-'
)

function focusHeight() {
  nextTick(() => {
    heightInput.value && heightInput.value.focus()
  })
}

function focusWeight() {
  nextTick(() => {
    weightInput.value && weightInput.value.focus()
  })
}

onMounted(load)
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
.metrics {
  margin-bottom: 1.5rem;
}
.row {
  display: flex;
  padding: 0.4rem 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}
.row.clickable {
  cursor: pointer;
}
.row.clickable:hover {
  background: rgba(255, 255, 255, 0.04);
}
.row .label {
  width: 140px;
  color: #94a3b8;
}
.inline-input {
  flex: 1;
  max-width: 160px;
  padding: 0.25rem 0.5rem;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 4px;
  background: rgba(0, 0, 0, 0.2);
  color: #e2e8f0;
  text-align: right;
}
.empty {
  margin-bottom: 1rem;
  color: #9ca3af;
}
.form .field {
  margin-bottom: 0.75rem;
}
.form .field label {
  display: block;
  margin-bottom: 0.25rem;
  color: #94a3b8;
  font-size: 0.9rem;
}
.form .field input {
  width: 100%;
  padding: 0.5rem;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 6px;
  background: rgba(0, 0, 0, 0.2);
  color: #e2e8f0;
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
.btn.danger {
  border-color: #f97373;
  color: #fecaca;
}
.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>

