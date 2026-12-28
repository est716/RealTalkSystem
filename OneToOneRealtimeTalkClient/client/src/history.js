// 顯示順序由舊到新；同一毫秒的訊息沿用後端 ObjectId 排序。
export function compare(a, b) {
  return a.timestamp.localeCompare(b.timestamp) || a.id.localeCompare(b.id)
}

// 歷史查詢與即時推送可能重疊，用訊息 ID 去重，再按顯示順序排列。
export function mergeHistory(current, incoming) {
  const unique = new Map(current.map(message => [message.id, message]))
  for (const message of incoming) unique.set(message.id, message)
  return [...unique.values()].sort(compare)
}

// 只用 HTTP 回應的末筆 ID 推進游標，避免即時訊息跳過中間尚未補回的頁面。
export async function catchUp(fetchPage, anchor, cancelled) {
  const missed = []
  // 原本空房沒有末筆 ID，使用保留值 start 從最早一筆開始。
  let after = anchor || 'start'
  // 切換房間或再次斷線時停止請求下一頁，呼叫端會丟棄已失效的結果。
  while (!cancelled()) {
    const page = await fetchPage({ after })
    missed.push(...page.messages)
    if (!page.hasMore) break
    after = page.messages.at(-1).id
  }
  return missed
}
