<script setup>
import { ref } from 'vue'
import { ArrowRight, Dices, ShieldCheck, Sparkles, UserRound } from '@lucide/vue'
import { createRole } from './session'
const name = ref('')
const busy = ref(false)
const error = ref(false)
const pick = items => items[Math.floor(Math.random()*items.length)]
// 隨機組合只用來提供暱稱建議，角色唯一性由後端 UUID 決定。
function randomName() {
  name.value = pick(['漂浮的','愛睏的','月光下的','發光的','悠哉的','迷路的','好奇的']) +
    pick(['水獺','小幽靈','海豹','雲朵','星星','小行星','白鯨','貓頭鷹'])
}
// 略過純空白名稱，並在建立期間阻擋重複送出。
async function enter() {
  if (!name.value.trim() || busy.value) return
  busy.value = true
  try { await createRole(name.value.trim()) }
  catch { error.value = true }
  finally { busy.value = false }
}
</script>
<template>
  <main class="welcome">
    <img class="world" src="/world.svg" alt="戴著耳機的小幽靈和夥伴坐在星球上聊天">
    <form class="entry" @submit.prevent="enter">
      <strong class="tag"><Sparkles :size="17"/> 匿名聊天室</strong>
      <h1>今天，你想當誰<span>？</span></h1>
      <p>取個暱稱，和陌生人聊聊生活裡的小事。</p>
      <label for="name">角色暱稱 <small>{{ name.length }} / 20</small></label>
      <div class="field"><UserRound/><input id="name" v-model="name" maxlength="20" autocomplete="off" placeholder="輸入你的暱稱"><button type="button" title="隨機暱稱" aria-label="隨機暱稱" @click="randomName"><Dices/></button></div>
      <p v-if="error" role="alert">連線失敗，請稍後再試。</p>
      <button class="primary" :disabled="busy || !name.trim()">{{busy?'正在進入…':'進入大廳'}} <ArrowRight :size="20"/></button>
      <small class="note"><ShieldCheck :size="17"/>不需註冊，關閉分頁後角色即消失</small>
    </form>
  </main>
</template>
