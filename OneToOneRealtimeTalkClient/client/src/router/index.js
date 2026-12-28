import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  // 使用一般網址路徑，新增頁面時也要更新後端 SpaRouteController 的轉送清單。
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/startPage'
    },
    {
      // 保留舊入口書籤，是否顯示角色建立頁由根元件判斷。
      path: '/welcomePage',
      name: 'WelcomePage',
      redirect: '/startPage'
    },
    {
      path: '/recent', name: 'Recent', component: () => import('../RoomLobbyPage.vue')
    },
    {
      path: '/startPage',
      name: 'StartPage',
      component: () => import('../RoomLobbyPage.vue')
    },
    {
      path: '/chatRoom/:roomId',
      name: 'ChatRoom',
      component: () => import('../ChatRoomPage.vue')
    }
  ],
})

export default router
