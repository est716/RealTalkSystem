<script setup>
import { ref, watch, onBeforeUnmount, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { LogOut, Send, ArrowDown, MessagesSquare } from '@lucide/vue'
import { api, connected, role, subscribe, send } from './session'
import { catchUp, compare, mergeHistory } from './history'
import { remember, forget } from './recent'

const id = useRoute().params.roomId
const router = useRouter()
const messages = ref([])
const draft = ref('')
const error = ref('')
const ready = ref(false)
const retry = ref(0)
const title = ref('聊天室')
const log = ref()
const unread = ref(false)
let joined = false
let generation = 0
const loadingOlder = ref(false)
const hasOlder = ref(false)
const olderError = ref(false)
const fetchPage = params => api.get(id + '/messages', { params })

async function older() {
  if (!ready.value || !hasOlder.value || loadingOlder.value) return
  const current = generation
  loadingOlder.value = true
  olderError.value = false
  try {
    const page = await fetchPage({ before: messages.value[0].id })
    if (current !== generation) return
    const box = log.value
    const offset = box.scrollHeight - box.scrollTop
    messages.value = mergeHistory(messages.value, page.messages)
    hasOlder.value = page.hasMore
    await nextTick()
    if (current === generation) box.scrollTop = box.scrollHeight - offset
  } catch (e) {
    if (current !== generation) return
    if (e.response?.status === 404) expired()
    else olderError.value = true
  } finally {
    if (current === generation) loadingOlder.value = false
  }
}

function onScroll() {
  const box = log.value
  if (box.scrollHeight - box.clientHeight - box.scrollTop <= 40) unread.value = false
  if (box.scrollTop <= 24 && !olderError.value) older()
}

async function bottom() {
  await nextTick()
  if (log.value) log.value.scrollTop = log.value.scrollHeight
  unread.value = false
}

function receive(message) {
  const box = log.value
  const near = !box || box.scrollHeight - box.clientHeight - box.scrollTop < 80
  const last = messages.value.at(-1)
  if (!last || compare(last, message) < 0) messages.value.push(message)
  else messages.value = mergeHistory(messages.value, [message])
  if (near || message.senderId === role.value.uuid) bottom()
  else unread.value = true
}

function expired() {
  joined = false
  forget(id)
  router.replace('/recent')
}

watch([connected, retry], async ([online], _, cleanup) => {
  ready.value = false
  if (!online) return
  if (!/^[0-9a-f-]{36}$/.test(id)) return expired()
  error.value = ''
  let cancelled = false
  const pending = []
  const unsubscribe = subscribe(id, message => {
    if (cancelled) return
    if (ready.value) receive(message)
    else pending.push(message)
  })
  async function checkRoom() {
    try {
      const rooms = await api.get('getRoomList')
      if (cancelled) return
      const room = rooms.find(room => room.id === id)
      if (!room) return expired()
      title.value = room.name
    } catch {
      if (!cancelled) error.value = '暫時無法確認房間狀態'
      return
    }
    error.value = ''
  }
  let timer
  cleanup(() => {
    generation++
    loadingOlder.value = false
    cancelled = true
    clearInterval(timer)
    unsubscribe()
  })
  try {
    const page = joined
      ? { messages: await catchUp(fetchPage, messages.value.at(-1)?.id, () => cancelled) }
      : await fetchPage({})
    if (cancelled) return
    if (!joined) hasOlder.value = page.hasMore
    messages.value = mergeHistory(messages.value, [...page.messages, ...pending])
    joined = ready.value = true
    bottom()
    timer = setInterval(checkRoom, 30000)
    checkRoom()
  } catch (e) {
    if (cancelled) return
    if (e.response?.status === 404) expired()
    else {
      cancelled = true
      pending.length = 0
      error.value = '無法載入聊天紀錄。'
    }
  }
}, { immediate: true })

onBeforeUnmount(() => {
  if (joined) remember(id)
})

function submit() {
  if (!draft.value.trim() || !ready.value) return
  try {
    send(id, draft.value.trim())
    draft.value = ''
  } catch { error.value = '傳送失敗，請稍後再試。' }
}
</script>
<template>
  <main class="panel chat">
    <header class="row">
      <MessagesSquare/>
      <h2>{{title}}</h2>
      <RouterLink to="/recent"><LogOut/>離開聊天室</RouterLink>
    </header>
    <p v-if="error" role="alert">{{error}}
      <button v-if="connected && !ready" class="older" @click="retry++">重新載入</button>
    </p>
    <p v-else-if="!ready">連線中…</p>
    <section role="log" ref="log" aria-label="聊天訊息" @scroll="onScroll">
      <button class="older" v-if="hasOlder" :disabled="!ready || loadingOlder" @click="older">
        {{ loadingOlder ? '載入中…' : olderError ? '載入失敗，點此重試' : '載入更早的訊息' }}
      </button>
      <p v-if="!messages.length && ready"><img src="/world.svg" width="142" alt="">和大家打聲招呼吧！</p>
      <article v-for="msg in messages" :key="msg.id" :class="{mine: msg.senderId === role.uuid}">
        <small>{{msg.senderName}} · #{{msg.senderId?.slice(0,5)}}　{{msg.timestamp?.slice(11,16)}}</small>
        <div>{{msg.content}}</div>
      </article>
    </section>
    <button v-if="unread" class="jump" @click="bottom"><ArrowDown/>新訊息</button>
    <form class="field" @submit.prevent="submit">
      <input v-model="draft" maxlength="2000" aria-label="輸入訊息" placeholder="輸入訊息…" autocomplete="off">
      <button class="primary" aria-label="送出" :disabled="!ready || !draft.trim()"><Send/></button>
    </form>
  </main>
</template>
<style scoped>
.chat{height:calc(100dvh - 126px);margin:0 auto;padding:0;display:flex;flex-direction:column;overflow:hidden;position:relative}
header{border-bottom:1px solid var(--line);padding:20px 24px;color:var(--purple)}
h2{font-size:20px;margin:0;color:#30284c;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
a{margin-left:auto;display:flex;align-items:center;gap:6px;font-size:14px;flex:none}
button.older{margin:auto;color:var(--purple);font-size:14px}
section{overflow-anchor:none;overflow:auto;flex:1;padding:16px 24px;background:#fcfbff}
p{text-align:center;padding:10px}
section p{margin-top:8vh}
img{display:block;margin:0 auto 16px}
article{display:flex;flex-direction:column;align-items:start;margin:12px 0;gap:5px;overflow-wrap:anywhere}
article div{background:#edeafa;padding:10px 16px;border-radius:4px 17px 17px;max-width:80%;white-space:pre-wrap}
.mine{align-items:end}
.mine div,.field .primary{background:var(--purple);color:white}
.mine div{border-radius:17px 4px 17px 17px}
.jump{position:absolute;bottom:92px;align-self:center;background:white;box-shadow:0 3px 15px #30284c22}
form{margin:14px}
.field .primary{min-height:40px;padding:10px 14px}
@media(max-width:600px){.chat{height:calc(100dvh - 78px)}section,header{padding:14px}form{margin:8px}}
</style>
