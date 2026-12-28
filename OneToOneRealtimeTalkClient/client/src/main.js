import { createApp } from 'vue'
import App from './App.vue'
import router from './router'

const app = createApp(App)

// 先安裝路由再掛載，讓首次直接開啟房間網址也能取得路徑參數。
app.use(router)

app.mount('#app')
