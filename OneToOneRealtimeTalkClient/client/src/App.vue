<script setup>
import { ref } from 'vue'
import { CircleHelp, X } from '@lucide/vue'
import { role, connected } from './session'
import RoleEntryPage from './RoleEntryPage.vue'
import './theme.css'
const help = ref()
</script>

<template>
  <header class="top">
    <RouterLink class="brand" to="/startPage"><img src="/orbit.svg" width="43" alt="">微觀世界</RouterLink>
    <span v-if="role" class="status"><i :class="{online:connected}"></i>{{ connected ? role.name : '重新連線中…' }}</span>
    <button class="help" aria-label="使用說明" @click="help.showModal()"><CircleHelp :size="19"/>使用說明</button>
  </header>
  <!-- 未建立角色時保留目前網址，建立成功後即可回到原本的房間。 -->
  <RoleEntryPage v-if="!role"/>
  <!-- 用路徑區分頁面實例，切換房間時讓舊元件解除訂閱並保存離房紀錄。 -->
  <RouterView v-else :key="$route.path"/>
  <dialog ref="help" aria-label="使用說明">
    <button class="close" aria-label="關閉" @click="help.close()"><X/></button>
    <h2>使用說明</h2>
    <h3>一個分頁，一個角色</h3>
    <p>暱稱可以重複，名字旁的短碼幫你辨識發言者。重新整理會嘗試恢復角色，斷線超過 60 秒可能需要重新建立。</p>
    <h3>所有房間都是公開的</h3>
    <p>任何角色都能加入並往上捲動，每次讀取 50 則歷史訊息。離開後可從「近期加入」回來，關閉分頁會清除清單。</p>
    <h3>最後一則訊息後 24 小時</h3>
    <p>沒有新訊息的房間會連同紀錄一起刪除。關閉分頁不會撤回訊息，請勿分享個人資料。</p>
  </dialog>
</template>
