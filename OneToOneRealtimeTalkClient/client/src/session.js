import axios from 'axios'
import { ref } from 'vue'
import { Client } from '@stomp/stompjs'

export const role = ref(JSON.parse(sessionStorage.getItem('role')))
export const connected = ref(false)
export const api = axios.create({ baseURL: '/api/rooms', timeout: 10000 })
let client

function expire() {
  client?.deactivate()
  sessionStorage.removeItem('role')
  role.value = null
  connected.value = false
}

api.interceptors.response.use(response => response.data, error => {
  if (error.response?.status === 401 && error.config.headers.Authorization === api.defaults.headers.common.Authorization) expire()
  return Promise.reject(error)
})

function connect() {
  const Authorization = 'Bearer ' + role.value.token
  api.defaults.headers.common.Authorization = Authorization
  const socket = new Client({
    brokerURL: location.origin.replace(/^http/, 'ws') + '/chatroom',
    connectHeaders: { Authorization },
    reconnectDelay: 2000,
    onConnect: () => { if (client === socket) connected.value = true },
    onWebSocketClose: () => {
      if (client !== socket) return
      connected.value = false
      if (role.value) api.get('getRoomList').catch(() => {})
    },
  })
  client = socket
  socket.activate()
}

export async function createRole(name) {
  const { data } = await axios.post('/api/user/createUser', name, { headers: { 'Content-Type': 'text/plain' } })
  sessionStorage.setItem('role', JSON.stringify(data))
  role.value = data
  connect()
}

export function subscribe(id, receive) {
  const socket = client
  const sub = socket.subscribe('/topic/' + id, frame => receive(JSON.parse(frame.body)))
  return () => { if (socket.connected) sub.unsubscribe() }
}

export function send(id, content) {
  client.publish({ destination: '/app/chat/' + id, headers: { 'content-type': 'application/json' }, body: JSON.stringify({ content }) })
}

if (role.value) connect()
