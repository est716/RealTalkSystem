// Only IDs live in the tab. Names and availability always come from the server.
const key = 'recentRooms'
const read = () => JSON.parse(sessionStorage.getItem(key) || '[]')
const save = ids => sessionStorage.setItem(key, JSON.stringify(ids))

export function remember(id) {
  save([id, ...read().filter(other => other !== id)])
}

export function forget(id) {
  save(read().filter(other => other !== id))
}

export function recentRooms(rooms) {
  const available = new Map(rooms.map(room => [room.id, room]))
  const ids = read().filter(id => available.has(id))
  save(ids)
  return ids.map(id => available.get(id))
}
