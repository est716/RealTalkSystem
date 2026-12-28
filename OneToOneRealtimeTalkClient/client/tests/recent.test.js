import test from 'node:test'
import assert from 'node:assert/strict'
import { remember, recentRooms, forget } from '../src/recent.js'

test('recent rooms stay ordered, unique, valid and local to one tab', () => {
  const tab = new Map()
  Object.defineProperty(globalThis, 'sessionStorage', { configurable: true, value: {
    getItem: key => tab.get(key),
    setItem: (key, value) => tab.set(key, value),
  } })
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
