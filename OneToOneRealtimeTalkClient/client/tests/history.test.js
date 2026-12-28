import test from 'node:test'
import assert from 'node:assert/strict'
import { catchUp, mergeHistory } from '../src/history.js'

test('same timestamp messages are sorted and concurrent pushes deduplicated', () => {
  const rows = ['c','b','a'].map(id => ({id, timestamp:'2026-01-01T01:00:00'}))
  assert.deepEqual(mergeHistory([rows[0]], rows).map(m => m.id), ['a','b','c'])
})

test('reconnect catches up past two pages including a previously empty room', async () => {
  for (const anchor of [undefined, '10']) {
    const start = Number(anchor || 0)
    const result = await catchUp(async ({after}) => {
      const n = after === 'start' ? 0 : Number(after)
      const count = Math.min(50, start + 121 - n)
      return {messages:Array.from({length:count}, (_,i) => ({id:String(n+i+1)})), hasMore:count === 50}
    }, anchor, () => false)
    assert.deepEqual(result.map(m => Number(m.id)), Array.from({length:121}, (_,i) => start+i+1))
  }
})
