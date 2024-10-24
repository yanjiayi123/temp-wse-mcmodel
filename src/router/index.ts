import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router' // npm install vue-router@4
import Home from '../components/Home.vue'
import About from '../components/About.vue'
import HelloWorld from '../components/HelloWorld.vue'
import Designer from '../components/Designer.vue'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/about',
    name: 'About',
    component: About
  },
  {
    path: '/hello',
    name: 'HelloWorld',
    component: HelloWorld
  },
  {
    path: '/designer',
    name: 'Designer',
    component: Designer
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
