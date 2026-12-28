import test from 'node:test'
import assert from 'node:assert/strict'
import { remember, recentRooms, forget } from '../src/recent.js'

test('recent rooms stay ordered, unique, valid and local to one tab', () => {
  // 以獨立的記憶體映射模擬分頁儲存空間，測試關閉分頁時清空資料。
  const tab = new Map()
  Object.defineProperty(globalThis, 'sessionStorage', { configurable: true, value: {
    getItem: key => tab.get(key),
    setItem: (key, value) => tab.set(key, value),
  } })
  // 用同名不同 ID 的房間驗證排序與去重不依賴顯示名稱。
  const a = { id: 'a', name: '同名' }
  const b = { id: 'b', name: '同名' }
  remember('a')
  remember('b')
  remember('a')
  assert.deepEqual(recentRooms([b, a]), [a, b])
  assert.deepEqual(recentRooms([b]), [b])
  assert.deepEqual(recentRooms([a, b]), [b])
  forget('b')
  assert.deepEqual(recentRooms([a, b]), [])
  remember('a')
  tab.clear()
  assert.deepEqual(recentRooms([a]), [])
})
