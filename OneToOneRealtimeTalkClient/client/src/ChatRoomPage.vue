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
const messageInput = ref()
const error = ref('')
const ready = ref(false)
const retry = ref(0)
const historyFailed = ref(false)
// 補訊失敗時保留原游標，避免新收到的即時訊息讓重試跳過缺漏區間。
let resumeFrom
const title = ref('聊天室')
const log = ref()
const unread = ref(false)
// 成功載入後才記錄曾經加入，避免將無效網址寫進近期清單。
let joined = false
// 區分每輪連線，排除斷線前送出、重連後才返回的舊分頁請求。
let generation = 0
const loadingOlder = ref(false)
const hasOlder = ref(false)
const olderError = ref(false)
const fetchPage = params => api.get(id + '/messages', { params })

// 以畫面最早一筆為界向前載入。按鈕與捲動事件共用同一個請求鎖。
async function older() {
  if (!ready.value || !hasOlder.value || loadingOlder.value) return
  const current = generation
  loadingOlder.value = true
  olderError.value = false
  try {
    const page = await fetchPage({ before: messages.value[0].id })
    if (current !== generation) return
    const box = log.value
    // 記住視窗頂端到內容底部的距離，插入舊訊息後還原原本的閱讀位置。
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

// 接近頂端時預先載入。失敗後改由使用者重試，避免捲動事件持續重送。
function onScroll() {
  const box = log.value
  if (box.scrollHeight - box.clientHeight - box.scrollTop <= 40) unread.value = false
  if (box.scrollTop <= 24 && !olderError.value) older()
}

// 等待 Vue 完成畫面更新，才可取得包含新訊息的完整高度。
async function bottom() {
  await nextTick()
  if (log.value) log.value.scrollTop = log.value.scrollHeight
  unread.value = false
}

// 正常到達的訊息直接附加；延遲到達或重複的訊息再合併排序。
function receive(message) {
  const box = log.value
  const near = !box || box.scrollHeight - box.clientHeight - box.scrollTop < 80
  const last = messages.value.at(-1)
  if (!last || compare(last, message) < 0) messages.value.push(message)
  else messages.value = mergeHistory(messages.value, [message])
  // 閱讀舊紀錄時保留位置，只有接近底部或自己發言才跳至最新訊息。
  if (near || message.senderId === role.value.uuid) bottom()
  else unread.value = true
}

// 先取消離房紀錄，再跳轉，避免卸載元件時把已失效的房間加回去。
function expired() {
  joined = false
  forget(id)
  router.replace('/recent')
}

// 每次連線成功或手動重試都建立新的訂閱，上一輪的清理函式會先執行。
watch([connected, retry], async ([online], _, cleanup) => {
  ready.value = false
  if (!online) return
  if (!/^[0-9a-f-]{36}$/.test(id)) return expired()
  error.value = ''
  let cancelled = false
  // 先訂閱再查歷史。查詢期間收到的即時訊息暫存在此，最後一起去重。
  const pending = []
  const unsubscribe = subscribe(id, message => {
    if (cancelled) return
    if (ready.value) receive(message)
    else pending.push(message)
  })
  // 房間可能在所有人都沒發言時過期，即使仍在線也要定期確認。
  async function checkRoom() {
    try {
      const rooms = await api.get('getRoomList')
      if (cancelled) return
      const room = rooms.find(room => room.id === id)
      if (!room) return expired()
      error.value = ''
      title.value = room.name
      return true
    } catch {
      if (!cancelled) error.value = '暫時無法確認房間狀態'
      return
    }
  }
  let timer
  // 停止輪詢與訂閱，並使仍在等待回應的請求失效。
  cleanup(() => {
    generation++
    loadingOlder.value = false
    cancelled = true
    clearInterval(timer)
    unsubscribe()
  })
  if (!historyFailed.value) resumeFrom = joined ? messages.value.at(-1)?.id ?? 'start' : undefined
  try {
    const page = resumeFrom
      ? { messages: await catchUp(fetchPage, resumeFrom, () => cancelled) }
      : await fetchPage({})
    if (cancelled) return
    if (!resumeFrom) hasOlder.value = page.hasMore
    messages.value = mergeHistory(messages.value, page.messages)
    historyFailed.value = false
    checkRoom()
  } catch (e) {
    if (cancelled) return
    if (e.response?.status === 404) return expired()
    historyFailed.value = true
    // 歷史服務暫時失敗時，另外確認房間仍有效，讓訂閱和發言繼續運作。
    if (!await checkRoom() || cancelled) {
      pending.length = 0
      cancelled = true
      return
    }
  }
  messages.value = mergeHistory(messages.value, pending)
  pending.length = 0
  joined = ready.value = true
  bottom()
  timer = setInterval(checkRoom, 30000)
}, { immediate: true })

// 只有曾成功進入且仍有效的房間才列入近期加入。
onBeforeUnmount(() => {
  if (joined) remember(id)
})

// 送出後等待後端廣播，避免本地先插入未確認的訊息。
function submit() {
  // 直接讀取輸入框，避免中文輸入法尚未同步到 Vue 時按鈕仍被停用。
  const input = messageInput.value
  const content = input.value.trim()
  if (!content || !connected.value || !ready.value) return
  try {
    send(id, content)
    input.value = ''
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
    <p v-if="ready && historyFailed" role="alert">
      聊天紀錄載入失敗，仍可收發即時訊息。
      <button class="older" @click="retry++">重新載入紀錄</button>
    </p>
    <section role="log" ref="log" aria-label="聊天訊息" @scroll="onScroll">
      <button class="older" v-if="hasOlder" :disabled="!ready || loadingOlder" @click="older">
        {{ loadingOlder ? '載入中…' : olderError ? '載入失敗，點此重試' : '載入更早的訊息' }}
      </button>
      <p v-if="!messages.length && ready && !historyFailed"><img src="/world.svg" width="142" alt="">和大家打聲招呼吧！</p>
      <article v-for="msg in messages" :key="msg.id" :class="{mine: msg.senderId === role.uuid}">
        <small>{{msg.senderName}} · #{{msg.senderId?.slice(0,5)}}　{{msg.timestamp?.slice(11,16)}}</small>
        <div>{{msg.content}}</div>
      </article>
    </section>
    <button v-if="unread" class="jump" @click="bottom"><ArrowDown/>新訊息</button>
    <form class="field" @submit.prevent="submit">
      <input ref="messageInput" required maxlength="2000" aria-label="輸入訊息" placeholder="輸入訊息…" autocomplete="off">
      <button type="submit" class="primary" aria-label="送出" :disabled="!connected || !ready"><Send/></button>
    </form>
  </main>
</template>
<style scoped>
.chat{height:calc(100dvh - 126px);margin:0 auto;padding:0;display:flex;flex-direction:column;overflow:hidden;position:relative}
header{border-bottom:1px solid var(--line);padding:20px 24px;color:var(--purple)}
h2{font-size:20px;margin:0;color:#30284c;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
a{margin-left:auto;display:flex;align-items:center;gap:6px;font-size:14px;flex:none}
button.older{margin:auto;color:var(--purple);font-size:14px}
/* 停用瀏覽器自動捲動定位，避免與載入舊訊息時手動還原的位置互相干擾。 */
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
