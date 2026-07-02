import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/Login' },
  { path: '/Login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/Register', name: 'Register', component: () => import('../views/Register.vue') },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    children: [
      { path: 'Home', name: 'Home', component: () => import('../views/Home.vue') },
      { path: 'ContactList', name: 'ContactList', component: () => import('../views/ContactList.vue') },
      { path: 'AddNewCt', name: 'AddNewCt', component: () => import('../views/AddNewCt.vue') },
      { path: 'BlackCtList', name: 'BlackCtList', component: () => import('../views/BlackCtList.vue') },
      { path: 'DetailCt', name: 'DetailCt', component: () => import('../views/DetailCt.vue') },
      { path: 'Matter', name: 'Matter', component: () => import('../views/Matter.vue') },
      { path: 'MatterTimeline', name: 'MatterTimeline', component: () => import('../views/MatterTimeline.vue') },
      { path: 'Calendar', name: 'Calendar', component: () => import('../views/Calendar.vue') },
      { path: 'AddMatter', name: 'AddMatter', component: () => import('../views/AddMatter.vue') },
      { path: 'DetailMatter', name: 'DetailMatter', component: () => import('../views/DetailMatter.vue') },
      { path: 'Profile', name: 'Profile', component: () => import('../views/Profile.vue') },
      { path: 'Weather', name: 'Weather', component: () => import('../views/Weather.vue') },
      { path: 'NotificationCenter', name: 'NotificationCenter', component: () => import('../views/NotificationCenter.vue') }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

// =============================================
// 路由守卫 — 未登录时自动跳转登录页
// =============================================
router.beforeEach((to, from, next) => {
  const publicPages = ['/Login', '/Register']
  const authRequired = !publicPages.includes(to.path) && to.path !== '/'
  const token = sessionStorage.getItem('token')

  if (authRequired && !token) {
    next('/Login')
  } else {
    next()
  }
})

export default router
