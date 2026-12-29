// 只對顯示結果取交集，舊聊天室沒有標籤時仍會出現在未篩選的清單。
export function matchesRoom(room, query, selected) {
  return room.name?.toLowerCase().includes(query.trim().toLowerCase())
    && selected.every(id => room.tagIds?.includes(id))
}
