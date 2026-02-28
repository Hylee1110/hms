<template>
  <div class="page">
    <div class="card">
      <h1>个人信息</h1>
      <template v-if="loading && !profile">加载中...</template>
      <template v-else-if="profile">
        <div class="profile-grid">
          <div class="row"><span class="label">用户ID</span><span>{{ profile.user_id }}</span></div>
          <div class="row"><span class="label">用户名</span><span>{{ profile.username }}</span></div>
          <div class="row"><span class="label">真实姓名</span><span>{{ profile.real_name || '-' }}</span></div>
          <div class="row"><span class="label">身份证号</span><span>{{ profile.id_card || '-' }}</span></div>
          <div class="row"><span class="label">年龄</span><span>{{ profile.age ?? '-' }}</span></div>
          <div class="row"><span class="label">性别</span><span>{{ profile.gender_text ?? '-' }}</span></div>
          <div class="row"><span class="label">注册时间</span><span>{{ formatTime(profile.register_time) }}</span></div>
          <div class="row"><span class="label">更新时间</span><span>{{ formatTime(profile.update_time) }}</span></div>
        </div>
        <div class="actions">
          <button v-if="!editing" class="btn primary" @click="editing = true">修改资料</button>
          <template v-else>
            <form @submit.prevent="onUpdate" class="edit-form">
              <div class="field">
                <label>真实姓名</label>
                <input v-model="editForm.real_name" type="text" placeholder="2-50位" />
              </div>
              <div class="field">
                <label>身份证号</label>
                <input v-model="editForm.id_card" type="text" placeholder="18位" maxlength="18" />
              </div>
              <p v-if="error" class="error-msg">{{ error }}</p>
              <div class="btn-row">
                <button type="submit" class="btn primary" :disabled="saving">保存</button>
                <button type="button" class="btn" @click="cancelEdit">取消</button>
              </div>
            </form>
          </template>
        </div>
      </template>
      <p class="links">
        <router-link to="/password">修改密码</router-link>
        <a href="#" @click.prevent="onLogout">退出登录</a>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProfile, updateProfile } from '../api/user'
import { logout } from '../api/auth'

const router = useRouter()
const loading = ref(true)
const profile = ref(null)
const error = ref('')
const editing = ref(false)
const saving = ref(false)
const editForm = reactive({ real_name: '', id_card: '' })

function formatTime(t) {
  if (!t) return '-'
  const d = new Date(t)
  return d.toLocaleString('zh-CN')
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const res = await getProfile()
    profile.value = res.data
    editForm.real_name = res.data?.real_name || ''
  } catch (e) {
    error.value = e.message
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
  if (!editForm.real_name?.trim() && !editForm.id_card?.trim()) {
    error.value = '至少填写一项'
    return
  }
  saving.value = true
  try {
    const res = await updateProfile({
      real_name: editForm.real_name?.trim() || undefined,
      id_card: editForm.id_card?.trim() || undefined,
    })
    profile.value = res.data
    editing.value = false
  } catch (e) {
    error.value = e.message
  } finally {
    saving.value = false
  }
}

async function onLogout() {
  await logout()
  router.push({ name: 'Login' })
}

onMounted(() => load())
</script>

<style scoped>
.page { padding: 2rem; max-width: 560px; margin: 0 auto; }
.card h1 { margin-bottom: 1rem; font-size: 1.25rem; }
.profile-grid { margin-bottom: 1.5rem; }
.row { display: flex; padding: 0.4rem 0; border-bottom: 1px solid rgba(255,255,255,0.06); }
.row .label { width: 100px; color: #94a3b8; }
.edit-form .field { margin-bottom: 0.75rem; }
.edit-form .field label { display: block; margin-bottom: 0.25rem; color: #94a3b8; font-size: 0.9rem; }
.edit-form .field input { width: 100%; padding: 0.5rem; border: 1px solid rgba(255,255,255,0.2); border-radius: 6px; background: rgba(0,0,0,0.2); color: #e2e8f0; }
.error-msg { color: #f87171; font-size: 0.9rem; margin-bottom: 0.5rem; }
.btn-row { display: flex; gap: 0.5rem; margin-top: 0.5rem; }
.btn { padding: 0.5rem 1rem; border: 1px solid rgba(255,255,255,0.2); border-radius: 6px; background: rgba(255,255,255,0.1); color: #e2e8f0; cursor: pointer; }
.btn.primary { background: #3b82f6; border-color: #3b82f6; color: #fff; }
.btn:disabled { opacity: 0.6; cursor: not-allowed; }
.actions { margin-bottom: 1rem; }
.links { margin-top: 1rem; }
.links a { color: #60a5fa; margin-right: 1rem; }
</style>
