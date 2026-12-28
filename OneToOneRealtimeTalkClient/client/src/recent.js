// 分頁只保存房間 ID，名稱與是否仍可加入都以伺服器清單為準。
const key = 'recentRooms'
const read = () => JSON.parse(sessionStorage.getItem(key) || '[]')
const save = ids => sessionStorage.setItem(key, JSON.stringify(ids))

// 最近離開的房間排在最前面；再次離開同一房間時更新位置。
export function remember(id) {
  save([id, ...read().filter(other => other !== id)])
}

// 收到房間已失效的回應時立即移除該筆紀錄。
export function forget(id) {
  save(read().filter(other => other !== id))
}

// 只在成功取得完整清單後呼叫，避免暫時斷網或搜尋篩選清空紀錄。
export function recentRooms(rooms) {
  const available = new Map(rooms.map(room => [room.id, room]))
  const ids = read().filter(id => available.has(id))
  save(ids)
  return ids.map(id => available.get(id))
}
