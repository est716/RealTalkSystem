<script setup>
import { ref } from 'vue'
import { api } from './session'

const name = ref('')
const busy = ref(false)
const feedback = ref('')
async function propose() {
  if (busy.value || !name.value) return
  busy.value = true
  try {
    await api.post('/api/tags/proposals', { name: name.value }, { baseURL: '/' })
    feedback.value = '已匿名送審。通過後即可選取，請稍後重新整理。'
    name.value = ''
  } catch (e) {
    feedback.value = ({
      400: '請輸入 1 至 20 個有效字元。',
      409: '標籤已存在或審核中。',
      429: '請等待 5 秒再試。',
    })[e.response?.status] || '送審失敗，請稍後再試。'
  } finally { busy.value = false }
}
</script>
<template>
  <details>
    <summary>找不到興趣？申請新標籤</summary>
    <form class="field" @submit.prevent="propose">
      <input aria-label="新標籤名稱" v-model.trim="name" required placeholder="標籤名稱，最多 20 字" :disabled="busy">
      <button :disabled="busy || !name">送審</button>
    </form>
    <p role="status">{{ feedback }}</p>
  </details>
</template>
<style scoped>
details{font-size:14px;color:var(--purple);margin-top:14px}
summary{cursor:pointer}
form{margin-top:8px}
</style>
