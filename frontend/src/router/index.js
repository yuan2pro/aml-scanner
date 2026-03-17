import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import BlacklistManage from '../views/BlacklistManage.vue'
import Scan from '../views/Scan.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/blacklist',
    name: 'BlacklistManage',
    component: BlacklistManage
  },
  {
    path: '/scan',
    name: 'Scan',
    component: Scan
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
