import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login',
    },
    {
      path: '/home',
      name: 'home',
      component: () => import('@/components/layout/LayoutView.vue')
    },
    {
      path: '/login',
      name: 'login',
      meta:{
        noAuth: true // 避免无限循环守卫
      },
      component: () => import('@/views/login/LoginView.vue')
    }
  ]
})

// 路由前置守卫，验证身份
router.beforeEach((to, from, next) => {
  if (to.meta.noAuth || localStorage.getItem('token')) {
    next()
  } else {
    router.push('/login')
  }
})

export default router
