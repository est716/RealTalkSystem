<script setup>
import axios from 'axios'
import { ref, onMounted } from 'vue'
import { ShieldCheck, RefreshCw, LogOut } from '@lucide/vue'

const admin = axios.create({ baseURL: '/api/admin', timeout: 10000 })
const loggedIn = ref(false)
const username = ref('')
const password = ref('')
const items = ref([])
const busy = ref(false)
const notice = ref('')
const page = ref(0)

// 登入及登出都會更換工作階段，每次異動前向伺服器取得當前 CSRF 憑證。
async function post(url, body) {
  const { data } = await admin.get('csrf')
  return admin.post(url, body, { headers: { [data.headerName]: data.token } })
}
async function load(index = 0) {
  const response = await admin.get('tag-reviews', { params: { page: index } })
  if (!response.data.length && index > 0) return load(index - 1)
  items.value = response.data
  page.value = index
  loggedIn.value = true
}
async function run(action, initial = false) {
  if (busy.value) return
  busy.value = true
  notice.value = ''
  try {
    await action()
  } catch (e) {
    const status = e.response?.status
    if (status === 401 || status === 403) {
      loggedIn.value = false
      items.value = []
      if (!initial) notice.value = '登入失敗或工作階段已到期，請重新登入。'
    } else notice.value = status === 409 ? '這筆申請已處理，請重新整理。' : '操作失敗，請稍後重試。'
  } finally { busy.value = false }
}
async function login() {
  const form = new URLSearchParams({ username: username.value, password: password.value })
  password.value = ''
  await post('login', form)
  await load()
}
async function logout() {
  await post('logout')
  loggedIn.value = false
  username.value = ''
  items.value = []
}
async function decide(item, decision) {
  const result = await post('tag-reviews/' + item.id + '/decision', { decision })
  notice.value = result.status === 202 ? '已核准，等待系統發布。' : '已完成審核。'
  await load(page.value)
}
onMounted(() => run(() => load(), true))
</script>
<template>
  <main class="panel" :class="{ login: !loggedIn }">
    <header class="row">
      <ShieldCheck/><h1>標籤審核</h1>
      <button v-if="loggedIn" :disabled="busy" @click="run(logout)"><LogOut/>登出</button>
    </header>
    <p role="status">{{ notice }}</p>
    <form v-if="!loggedIn" @submit.prevent="run(login)">
      <label for="user">管理員帳號</label>
      <div class="field"><input id="user" v-model="username" required autocomplete="username"></div>
      <label for="password">密碼</label>
      <div class="field"><input id="password" v-model="password" required type="password" autocomplete="current-password"></div>
      <button class="primary" :disabled="busy">登入</button>
    </form>
    <template v-else>
      <div class="row">待審申請 · 第 {{ page + 1 }} 頁
        <button :disabled="busy" @click="run(() => load(page))"><RefreshCw/>重新整理</button>
      </div>
      <p v-if="!items.length && !busy">目前沒有待審標籤。</p>
      <article v-for="item in items" :key="item.id" class="row">
        <div><strong>{{ item.displayName }}</strong><small>{{ new Date(item.submittedAt).toLocaleString() }}</small></div>
        <button :disabled="busy" @click="run(() => decide(item, 'REJECT'))">駁回</button>
        <button class="primary" :disabled="busy" @click="run(() => decide(item, 'APPROVE'))">通過</button>
      </article>
      <footer class="row">
        <button v-if="page" :disabled="busy" @click="run(() => load(page - 1))">上一頁</button>
        <button v-if="items.length === 20" :disabled="busy" @click="run(() => load(page + 1))">下一頁</button>
      </footer>
    </template>
  </main>
</template>
<style scoped>
.panel{margin:8vh auto}
.login{max-width:440px}
h1{font-size:24px;margin:0}
header,footer,p{color:var(--purple)}
.row{flex-wrap:wrap}
.row button:first-of-type{margin-left:auto}
form button{margin-top:24px;width:100%}
article{border-top:1px solid var(--line);padding:16px 0}
article div{flex:1;overflow-wrap:anywhere;min-width:130px}
small{display:block;color:var(--muted);margin-top:6px}
</style>
