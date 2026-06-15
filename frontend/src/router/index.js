import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/Login'
  },
  {
    path: '/Profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue')
  },
  {
    path: '/Register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/Login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/ContactList',
    name: 'ContactList',
    component: () => import('../views/ContactList.vue')
  },
  {
    path: '/AddNewCt',
    name: 'AddNewCt',
    component: () => import('../views/AddNewCt.vue')
  },
  {
    path: '/BlackCtList',
    name: 'BlackCtList',
    component: () => import('../views/BlackCtList.vue')
  },
  {
    path: '/DetailCt',
    name: 'DetailCt',
    component: () => import('../views/DetailCt.vue')
  },
  {
    path: '/Matter',
    name: 'Matter',
    component: () => import('../views/Matter.vue')
  },
  {
    path: '/AddMatter',
    name: 'AddMatter',
    component: () => import('../views/AddMatter.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
