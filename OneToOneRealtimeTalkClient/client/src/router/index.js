import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/startPage'
    },
    {
      path: '/welcomePage',
      name: 'WelcomePage',
      redirect: '/startPage'
    },
    {
      path: '/recent', name: 'Recent', component: () => import('../StartPage.vue')
    },
    {
      path: '/startPage',
      name: 'StartPage',
      component: () => import('../StartPage.vue')
    },
    {
      path: '/chatRoom/:roomId',
      name: 'ChatRoom',
      component: () => import('../RoomPage.vue')
    }
  ],
})

export default router
