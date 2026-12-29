import test from 'node:test'
import assert from 'node:assert/strict'
import { matchesRoom } from '../src/roomFilter.js'

test('房名搜尋和多個標籤都必須符合，房間可以有額外標籤', () => {
  const room = { name: 'Jazz 樂團', tagIds: ['音樂', '電影', '遊戲'] }
  assert.ok(matchesRoom(room, ' jazz ', ['電影', '音樂']))
  assert.ok(!matchesRoom(room, '', ['電影', '閱讀']))
  assert.ok(!matchesRoom(room, '鋼琴', ['音樂']))
})

test('無標籤的舊房間只在未篩選時出現', () => {
  const room = { name: '舊房間' }
  assert.ok(matchesRoom(room, '', []))
  assert.ok(!matchesRoom(room, '', ['電影']))
})
