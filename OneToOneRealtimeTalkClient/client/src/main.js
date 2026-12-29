import { createApp } from 'vue'
import './theme.css'

// 後台不載入匿名角色模組，避免開啟審核頁時重新連線聊天室。
async function start() {
  if (location.pathname === '/admin/tag-reviews') {
    const { default: Review } = await import('./TagReviewPage.vue')
    createApp(Review).mount('#app')
    return
  }
  const [{ default: App }, { default: router }] = await Promise.all([import('./App.vue'), import('./router')])
  createApp(App).use(router).mount('#app')
}
start()
