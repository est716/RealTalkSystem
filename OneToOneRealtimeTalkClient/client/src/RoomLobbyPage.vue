<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Clock3, Compass, Plus, RefreshCw, Search, History, ChevronRight, X, MessagesSquare } from '@lucide/vue'
import { api } from './session'
import TagPicker from './TagPicker.vue'
import TagProposalForm from './TagProposalForm.vue'
import { matchesRoom } from './roomFilter'
import { recentRooms } from './recent'

// 大廳與近期清單共用元件。根元件會在路徑切換時建立新的頁面實例。
const recent = useRoute().name === 'Recent'
const router = useRouter()
const rooms = ref(null)
const tags = ref([])
const filters = ref([])
const chosen = ref([])
const tagNames = computed(() => new Map(tags.value.map(tag => [tag.id, tag.displayName])))
const createError = ref('')
const name = ref('')
const error = ref('')
const busy = ref(false)
let timer
let request = 0

// 輪詢與視窗重新取得焦點可能同時觸發請求，只有最新回應可以更新清單。
async function refresh() {
  const version = ++request
  try {
    const [list, approved] = await Promise.all([
      api.get('getRoomList'), api.get('/api/tags', { baseURL: '/' }),
    ])
    if (version !== request) return
    // 用完整房間清單排除失效項目，之後才套用使用者的搜尋條件。
    tags.value = approved
    const history = recentRooms(list)
    rooms.value = recent ? history : list
    error.value = ''
  } catch {
    if (version === request) error.value = '無法更新清單，請稍後重試。'
  }
}

// 取得後端分配的房間識別碼後再導向，允許不同房間使用相同名稱。
async function create() {
  if (busy.value || !chosen.value.length) return
  busy.value = true
  try {
    const room = await api.post('createRoom', { roomName: name.value, tagIds: chosen.value })
    router.push('/chatRoom/' + room.id)
  } catch { createError.value = '建立失敗，請確認標籤後重試。' }
  finally { busy.value = false }
}

// 開啟頁面時立即同步，頁面停留期間定時更新，切回分頁時再查一次。
onMounted(() => {
  refresh()
  timer = setInterval(refresh, 30000)
  window.addEventListener('focus', refresh)
})
// 失效化未完成的請求並解除監聽，避免離開大廳後繼續輪詢。
onUnmounted(() => {
  request++
  clearInterval(timer)
  window.removeEventListener('focus', refresh)
})
const query = ref('')
const dialog = ref()
// 近期清單沿用離開順序；所有聊天室則依最後活躍時間排序。
const visible = computed(() => {
  const matches = (rooms.value || []).filter(room => matchesRoom(room, query.value, filters.value))
  return recent ? matches : matches.sort((a,b) => b.lastActiveAt.localeCompare(a.lastActiveAt))
})
// 與後端過期判斷使用同一個時間基準，不依賴使用者的時區或裝置時鐘。
function lastActive(minutes) {
  if (minutes < 1) return '剛剛活躍'
  return (minutes < 60 ? minutes + ' 分鐘' : Math.floor(minutes/60) + ' 小時') + '前活躍'
}
</script>
<template>
  <main class="panel">
    <div class="row">
      <h1>聊天室大廳</h1>
      <button class="primary" @click="dialog.showModal()"><Plus/>建立聊天室</button>
    </div>
    <p>連續 24 小時沒有新訊息，房間和聊天紀錄就會消失。</p>
    <nav>
      <RouterLink to="/startPage"><Compass/>所有聊天室</RouterLink>
      <RouterLink to="/recent"><History/>近期加入</RouterLink>
      <button title="重新整理" aria-label="重新整理" @click="refresh"><RefreshCw/></button>
    </nav>
    <div class="field"><Search/><input type="search" aria-label="搜尋聊天室" v-model="query" placeholder="搜尋聊天室名稱"></div>
    <details class="filters">
      <summary>興趣篩選 · {{ filters.length ? filters.map(id => tagNames.get(id)).join(' ＋ ') : '全部' }}</summary>
      <TagPicker v-model="filters" :tags="tags" label="同時包含所選標籤"/>
    </details>
    <p v-if="error && !dialog?.open" role="alert">{{ error }}</p>
    <p v-else-if="!rooms">載入中…</p>
    <section v-else-if="!visible.length">
      <img src="/world.svg" width="132" alt="">
      <h3>{{ query || filters.length ? '找不到符合的聊天室' : recent ? '還沒有近期加入的聊天室' : '邀請大家聊點什麼吧！' }}</h3>
      <p>{{query || filters.length ? '試試其他關鍵字或清除標籤' : recent ? '離開聊天室後，你可以在這裡找到它。' : '目前沒有聊天室，建立第一個話題吧。'}}</p>
    </section>
    <RouterLink class="room" v-for="room in visible" :key="room.id" :to="'/chatRoom/' + room.id">
      <b><MessagesSquare/></b>
      <div>{{room.name}}
        <div class="badges"><em v-for="id in room.tagIds" :key="id">#{{ tagNames.get(id) }}</em></div>
        <small><Clock3 :size="14"/> {{lastActive(room.idleMinutes)}} · #{{room.id.slice(0,5)}}</small></div>
      <span>加入 <ChevronRight/></span>
    </RouterLink>
    <dialog ref="dialog" @close="name='';chosen=[];createError=''">
      <button class="close" aria-label="關閉" @click="dialog.close()"><X/></button>
      <h2>建立聊天室</h2>
      <p>房間對所有人開放，建立者無法手動刪除。</p>
      <form @submit.prevent="create">
        <label for="room">聊天室名稱</label>
        <div class="field"><input id="room" autofocus maxlength="40" v-model.trim="name" required placeholder="例如：今天的小確幸"></div>
        <TagPicker v-model="chosen" :tags="tags" label="興趣標籤（必選 1 至 3 個）"/>
        <p v-if="error || createError" role="alert">{{createError || error}}</p>
        <button class="primary" :disabled="busy || !name || !chosen.length">建立並加入</button>
      </form>
      <TagProposalForm />
    </dialog>
  </main>
</template>
<style scoped>
.row{justify-content:space-between;margin-bottom:14px}
h1{margin:0}
nav{margin:24px 0;border-bottom:1px solid var(--line);gap:24px;color:var(--muted)}
nav a,.room span,.room small,.room b{display:flex;align-items:center;gap:6px}
nav a{padding:14px 0;border-bottom:3px solid transparent;font-weight:600}
nav .router-link-active{border-color:var(--purple)}
nav button,.room span{margin-left:auto}
.room{padding:18px 8px;gap:16px;border-bottom:1px solid var(--line);font-weight:bold}
.room b{background:#eeeaff;color:#7555cb;border-radius:16px;padding:14px}
.room:nth-of-type(even) b{background:#fff0db;color:#aa6421}
.room div{overflow-wrap:anywhere}
.room span{color:var(--purple);font-size:14px;flex:none}
.room small{margin-top:4px}
.room small svg{width:14px}
section{text-align:center;padding:26px 0}
h3{margin:10px 0}
dialog{width:440px;max-height:92dvh;overflow:auto}
.filters{margin:14px 0;color:var(--purple);font-size:14px;overflow-wrap:anywhere}
summary{cursor:pointer;font-weight:600}
.badges{display:flex;flex-wrap:wrap;gap:6px;margin:5px 0}
em{font-size:12px;font-style:normal;color:var(--purple);background:var(--soft);border-radius:12px;padding:3px 8px}
form > button{width:100%;margin-top:20px}
@media(max-width:580px){
nav{gap:10px;font-size:14px}
h1{font-size:21px}
.primary{font-size:14px;padding:8px;min-height:40px}
.room{gap:8px;padding:14px 0}
.room b{padding:9px}
.room small{font-size:11px}
}

@media(max-width:360px){
  .row{flex-wrap:wrap}
  nav{gap:6px}
}
</style>
