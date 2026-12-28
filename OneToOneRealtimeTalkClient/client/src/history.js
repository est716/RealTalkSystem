// MongoDB orders messages by millisecond timestamp, then ObjectId.
export function compare(a, b) {
  return a.timestamp.localeCompare(b.timestamp) || a.id.localeCompare(b.id)
}

export function mergeHistory(current, incoming) {
  const unique = new Map(current.map(message => [message.id, message]))
  for (const message of incoming) unique.set(message.id, message)
  return [...unique.values()].sort(compare)
}

// Advance only from the HTTP page, never from a concurrent STOMP notification.
export async function catchUp(fetchPage, anchor, cancelled) {
  const missed = []
  let after = anchor || 'start'
  while (!cancelled()) {
    const page = await fetchPage({ after })
    missed.push(...page.messages)
    if (!page.hasMore) break
    after = page.messages.at(-1).id
  }
  return missed
}
