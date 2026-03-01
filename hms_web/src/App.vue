<template>
  <div class="app">
    <header class="header">
      <h1>HMS - 健康管理系统</h1>
      <nav class="nav">
        <template v-if="token">
          <template v-if="isAdmin">
            <router-link to="/admin/users">用户列表</router-link>
          </template>
          <template v-else>
            <router-link to="/body-metrics">身体指标</router-link>
            <router-link to="/heart-stream">心率实时流</router-link>
            <router-link to="/profile">个人中心</router-link>
            <router-link to="/password">修改密码</router-link>
          </template>
          <a href="#" @click.prevent="handleLogout">退出登录</a>
        </template>
        <template v-else>
          <router-link to="/login">登录</router-link>
          <router-link to="/register">注册</router-link>
        </template>
      </nav>
    </header>

    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getCurrentUserInfo, getToken, setCurrentUserInfo, setToken } from './api/request'

const router = useRouter()
const route = useRoute()

const token = ref(getToken())
const userInfo = ref(getCurrentUserInfo())

const isAdmin = computed(() => userInfo.value?.role === 1)

watch(
  () => route.path,
  () => {
    token.value = getToken()
    userInfo.value = getCurrentUserInfo()
  },
  { immediate: true }
)

function handleLogout() {
  setToken(null)
  setCurrentUserInfo(null)
  router.push({ name: 'Login' })
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body {
  font-family: system-ui, -apple-system, sans-serif;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  min-height: 100vh;
  color: #e8e8e8;
}
.app { max-width: 1080px; margin: 0 auto; padding: 0 1rem 2rem; }
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 0;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.header h1 { font-size: 1.25rem; font-weight: 600; }
.nav { display: flex; gap: 1rem; flex-wrap: wrap; }
.nav a { color: #94a3b8; text-decoration: none; }
.nav a:hover, .nav a.router-link-active { color: #60a5fa; }
.main { padding-top: 1rem; }
.card {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 1.5rem;
}
</style>