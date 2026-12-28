import axios from 'axios'
import { ref } from 'vue'
import { Client } from '@stomp/stompjs'

// 分頁重新整理時從 sessionStorage 還原角色，憑證是否仍有效由伺服器判定。
export const role = ref(JSON.parse(sessionStorage.getItem('role')))
export const connected = ref(false)
// 只有房間 API 使用此實例。建立新角色時不應附帶前一個角色的憑證。
export const api = axios.create({ baseURL: '/api/rooms', timeout: 10000 })
let client

// 憑證失效後停止自動重連，清除分頁身分，讓入口重新顯示暱稱表單。
function expire() {
  client?.deactivate()
  sessionStorage.removeItem('role')
  role.value = null
  connected.value = false
}

api.interceptors.response.use(response => response.data, error => {
  // 延遲抵達的舊請求也可能回傳 401，只清除與本次請求相同的憑證。
  if (error.response?.status === 401 && error.config.headers.Authorization === api.defaults.headers.common.Authorization) expire()
  return Promise.reject(error)
})

// 同一分頁共用一條 STOMP 連線，切換聊天室只需更換訂閱。
function connect() {
  const Authorization = 'Bearer ' + role.value.token
  api.defaults.headers.common.Authorization = Authorization
  const socket = new Client({
    // 沿用目前的主機與連接埠，HTTPS 頁面會使用加密的 WSS。
    brokerURL: location.origin.replace(/^http/, 'ws') + '/chatroom',
    // 身分憑證放在 STOMP CONNECT 訊框，避免出現在網址或存取紀錄。
    connectHeaders: { Authorization },
    reconnectDelay: 2000,
    onConnect: () => { if (client === socket) connected.value = true },
    onWebSocketClose: () => {
      // 忽略被取代的連線事件，避免舊連線關閉時誤改新角色狀態。
      if (client !== socket) return
      connected.value = false
      // 透過 HTTP 檢查憑證是否已過期。暫時斷網時仍交由 STOMP 重連。
      if (role.value) api.get('getRoomList').catch(() => {})
    },
  })
  client = socket
  socket.activate()
}

// 以純文字提交暱稱，由後端分配唯一識別碼與私密憑證。
export async function createRole(name) {
  const { data } = await axios.post('/api/user/createUser', name, { headers: { 'Content-Type': 'text/plain' } })
  sessionStorage.setItem('role', JSON.stringify(data))
  role.value = data
  connect()
}

// 回傳取消訂閱函式，固定使用建立訂閱時的連線。
export function subscribe(id, receive) {
  const socket = client
  const sub = socket.subscribe('/topic/' + id, frame => receive(JSON.parse(frame.body)))
  return () => { if (socket.connected) sub.unsubscribe() }
}

// 只傳內文，伺服器從連線取得角色，並以目的地決定房間。
export function send(id, content) {
  client.publish({ destination: '/app/chat/' + id, headers: { 'content-type': 'application/json' }, body: JSON.stringify({ content }) })
}

// 重新整理後立即嘗試在寬限期內恢復連線。
if (role.value) connect()
