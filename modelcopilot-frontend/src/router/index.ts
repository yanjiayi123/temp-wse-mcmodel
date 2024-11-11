import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router' // npm install vue-router@4
import App from '../App.vue'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    name: 'Home',
    component: App
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
